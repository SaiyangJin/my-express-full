package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.service.convert.PointConvert;
import com.github.computer114514.transport.service.entity.WaybillEntity;
import com.github.computer114514.transport.service.entity.route.RouteEntity;
import com.github.computer114514.transport.service.mapper.WayBillMapper;
import com.github.computer114514.transport.service.repository.RouteRepository;
import com.github.computer114514.transport.service.service.MapService;
import com.github.computer114514.transport.service.service.RouteService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonLineString;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Slf4j
public class RouteServiceImpl implements RouteService {
    @Resource
    private OrganFeign organFeign;
    @Resource
    private RouteRepository routeRepository;
    @Resource
    private MongoTemplate mongoTemplate;
    @Resource
    private MapService mapService;
    @Resource
    private WayBillMapper wayBillMapper;
    @Autowired
    private PointConvert pointConvert;

    @Override
    public RouteDTO create(RouteDTO routeDTO) {
        //你这可以在前端校验啊，机构问题，如果不是营业部就返回不在营业范围，这是前端干的事情哦，不应该在rabbitmq的接受者干，因为不好返回错误给前端。
        Long startBid = routeDTO.getStartId();
        Long endBid = routeDTO.getEndId();
        String orderId = routeDTO.getOrderId();
        //1,处理机构
        if(ObjectUtil.hasEmpty(startBid,endBid, orderId)){
            throw new MyException("创建路线参数错误!不得为空");
        }
        OrganDTO startOrganId = organFeign.getById(startBid);
        OrganDTO endOrganId = organFeign.getById(endBid);
        if(ObjectUtil.hasEmpty(startOrganId,endOrganId)){
            throw new MyException("创建路线,机构找不到!");
        }
        List<Map<String, Object>> organList = routeRepository.findShortestPathNodes(startBid, endBid);
        if(organList.size()<3){
            throw new MyException("出现了规划不出来的情况!");
        }
        //2,只做计算返回路线DTO；Mongo 的持久化由运单事务里的 mongo outbox 异步完成
        List<Point> points = new ArrayList<>();
        List<Long> OrganIdList = new ArrayList<>();
        for (Map<String, Object> stringObjectMap : organList) {
            Point point = new Point(Convert.toDouble(stringObjectMap.get("longitude"))
                    , Convert.toDouble(stringObjectMap.get("latitude")));
            points.add(point);
            OrganIdList.add(Convert.toLong(stringObjectMap.get("bid")));
        }
        log.info("{}到{}的路线规划完毕,订单号{}", startBid, endBid, orderId);
        RouteDTO routeDTO1 = new RouteDTO();
        routeDTO1.setStartId(startBid);
        routeDTO1.setEndId(endBid);
        routeDTO1.setOrderId(orderId);
        routeDTO1.setOrganIdList(OrganIdList);
        routeDTO1.setPointList(pointConvert.pointListToPoints(points));
        return routeDTO1;
    }

    @Override
    public RouteDTO getRouteByOrderId(String orderId) {
        Query query = Query.query(Criteria.where("orderId").is(orderId));
        List<RouteEntity> routeEntities = mongoTemplate.find(query, RouteEntity.class);
        RouteEntity routeEntity;
        if(routeEntities.isEmpty()){
            // Mongo 路线还没被 outbox 中继写入（或历史数据缺失），按运单起终点重算并补写
            routeEntity = rebuildRoute(orderId);
            if(ObjectUtil.isEmpty(routeEntity)){
                return null;
            }
        }else{
            routeEntity = routeEntities.get(0);
        }
        if(ObjectUtil.isEmpty(routeEntity)){
            return null;
        }
        RouteDTO routeDTO = BeanUtil.copyProperties(routeEntity, RouteDTO.class);
        List<CoordinateDTO> list = routeEntity.getLine().getCoordinates().stream().map(one -> {
            CoordinateDTO coordinateDTO = new CoordinateDTO();
            coordinateDTO.setLongitude(one.getX());
            coordinateDTO.setLatitude(one.getY());
            return coordinateDTO;
        }).toList();
        routeDTO.setPointList(mapService.driverRoutePlan(list));
        return routeDTO;
    }

    /**
     * 根据运单记录的起终点机构，从 Neo4j 重新计算路线并写入 Mongo（_id = orderId，幂等覆盖）
     */
    private RouteEntity rebuildRoute(String orderId) {
        WaybillEntity waybill = wayBillMapper.selectOne(
                new LambdaQueryWrapper<WaybillEntity>()
                        .eq(WaybillEntity::getOrderId, orderId)
                        .last("LIMIT 1"));
        if(ObjectUtil.isEmpty(waybill)){
            return null;
        }
        List<Map<String, Object>> organList =
                routeRepository.findShortestPathNodes(waybill.getStartOrganId(), waybill.getEndOrganId());
        if(CollUtil.isEmpty(organList) || organList.size()<3){
            return null;
        }
        List<Point> points = new ArrayList<>();
        List<Long> organIdList = new ArrayList<>();
        for (Map<String, Object> stringObjectMap : organList) {
            points.add(new Point(Convert.toDouble(stringObjectMap.get("longitude"))
                    , Convert.toDouble(stringObjectMap.get("latitude"))));
            organIdList.add(Convert.toLong(stringObjectMap.get("bid")));
        }
        RouteEntity routeEntity = new RouteEntity();
        routeEntity.setId(orderId);
        routeEntity.setOrderId(orderId);
        routeEntity.setStartId(waybill.getStartOrganId());
        routeEntity.setEndId(waybill.getEndOrganId());
        routeEntity.setOrganIdList(organIdList);
        routeEntity.setLine(new GeoJsonLineString(points));
        mongoTemplate.save(routeEntity);
        log.info("订单{}的路线在Mongo中缺失，已根据运单重新生成", orderId);
        return routeEntity;
    }
}
