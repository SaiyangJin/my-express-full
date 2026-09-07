package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.service.entity.route.RouteEntity;
import com.github.computer114514.transport.service.repository.RouteRepository;
import com.github.computer114514.transport.service.service.MapService;
import com.github.computer114514.transport.service.service.RouteService;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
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
        //3,把存储之后的实体对象存入MongoDB(GeoStrLineString)
        RouteEntity routeEntity = new RouteEntity();
        //3.1构建geoJsonLineString和机构id列表
        List<Point> points = new ArrayList<>();
        List<Long> OrganIdList = new ArrayList<>();
        for (Map<String, Object> stringObjectMap : organList) {
            Point point = new Point(Convert.toDouble(stringObjectMap.get("longitude"))
                    , Convert.toDouble(stringObjectMap.get("latitude")));
            points.add(point);
            OrganIdList.add(Convert.toLong(stringObjectMap.get("bid")));
        }

        GeoJsonLineString geoJsonLineString = new GeoJsonLineString(points);
        //3.2构建对象对象
        routeEntity.setLine(geoJsonLineString);
        routeEntity.setStartId(startBid);
        routeEntity.setEndId(endBid);
        routeEntity.setOrderId(orderId);
        routeEntity.setOrganIdList(OrganIdList);
        //4，存入数据库
        mongoTemplate.save(routeEntity);
        log.info("{}到{}的路线规划完毕,订单号{}", startBid, endBid, orderId);
//          返回规划出来的路线
        RouteDTO routeDTO1 = BeanUtil.copyProperties(routeEntity, RouteDTO.class);
        routeDTO1.setPointList(routeEntity.getLine().getCoordinates().stream().map(one->{
            CoordinateDTO pointDTO = new CoordinateDTO();
            pointDTO.setLongitude(one.getX());
            pointDTO.setLatitude(one.getY());
            return pointDTO;
        }).toList());
        return routeDTO1;
    }

    @Override
    public RouteDTO getRouteByOrderId(String orderId) {
        Query query = Query.query(Criteria.where("orderId").is(orderId));
        List<RouteEntity> routeEntities = mongoTemplate.find(query, RouteEntity.class);
        if(routeEntities.isEmpty()){
            return null;
        }
        RouteEntity routeEntity = routeEntities.get(0);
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
}
