package com.github.computer114514.track.service.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.track.service.entity.route.RouteEntity;
import com.github.computer114514.track.service.repository.RouteRepository;
import com.github.computer114514.track.service.service.TrackService;
import dto.RouteDTO;
import enums.TrackExceptionEnum;
import jakarta.annotation.Resource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonLineString;
import org.springframework.stereotype.Service;
import org.springframework.data.geo.Point;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TrackServiceImpl implements TrackService {
@Resource
private RouteRepository routeRepository;
@Resource
private MongoTemplate mongoTemplate;


    @Override
//    public void create(Long startBid, Long endBid) {
    public void create(RouteDTO routeDTO) {
        //你这可以在前端校验啊，机构问题，如果不是营业部就返回不在营业范围，这是前端干的事情哦，不应该在rabbitmq的接受者干，因为不好返回错误给前端。

        //1,处理机构
//        if(ObjectUtil.hasEmpty(startBid,endBid)){
//            //如果有空的，就抛异常错误。
//            throw new RuntimeException(TrackExceptionEnum.ORGAN_ERROR.getValue());
//        }
//        OrganDTO startOrgan = organFeign.getById(startBid);
//        OrganDTO endOrgan = organFeign.getById(endBid);
//        if(startOrgan.getType())

        //2,调用规划路线
        List<Map<String, Object>> organList = routeRepository.findShortestPathNodes(routeDTO.getStartBid(), routeDTO.getEndBid());
        //3,把存储之后的实体对象存入MongoDB(GeoStrLineString)
        RouteEntity routeEntity = new RouteEntity();
        //3.1构建geoJsonLineString
        List<Point> points = new ArrayList<>();
        for (Map<String, Object> stringObjectMap : organList) {
            Point point = new Point(Convert.toDouble(stringObjectMap.get("longitude"))
                    , Convert.toDouble(stringObjectMap.get("latitude")));
            points.add(point);
        }
        GeoJsonLineString geoJsonLineString = new GeoJsonLineString(points);
        //3.2构建对象对象
        routeEntity.setLine(geoJsonLineString);
        routeEntity.setStartId(routeEntity.getStartId());
        routeEntity.setEndId(routeEntity.getEndId());
        routeEntity.setOrderId(routeDTO.getOrderId());
        //4，存入数据库
        mongoTemplate.save(routeEntity);
    }
}
