package com.github.computer114514.scope.service.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.CoordinateDTO;

import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import com.github.computer114514.scope.service.entity.OrganScopeEntity;
import com.github.computer114514.scope.service.service.OrganScopeService;
import jakarta.annotation.Resource;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.List;
@Service
public class OrganScopeServiceImpl implements OrganScopeService {

    @Resource
    private MongoTemplate mongoTemplate;


    @Override
    public OrganScopeDTO getOrganScope(Long id) {
        Query query = new Query(Criteria.where("organId").is(id));
        OrganScopeEntity organScopeEntity = mongoTemplate.findOne(query, OrganScopeEntity.class);
        if(ObjectUtil.isEmpty(organScopeEntity)||ObjectUtil.isEmpty(organScopeEntity.getGeoJsonPolygon())) {
            return OrganScopeDTO.builder().id(id).coordinateList(Collections.emptyList()).build();
        }
        List<CoordinateDTO> list = organScopeEntity.getGeoJsonPolygon().getCoordinates().get(0).getCoordinates().stream()
                .map(one -> CoordinateDTO.builder().longitude(one.getX()).latitude(one.getY()).build()).toList();

        return OrganScopeDTO.builder().id(id).coordinateList(list).build();
    }

    @Override
    public void save( OrganScopeDTO organScopeDTO) {
        Long organId = organScopeDTO.getId();
        List<CoordinateDTO> coordinateList = organScopeDTO.getCoordinateList();
        List<Point> list = coordinateList.stream().map(one -> new Point(one.getLongitude(), one.getLatitude()))
                .toList();
        //3,构建geoJsonPolygon
        GeoJsonPolygon geoJsonPolygon = new GeoJsonPolygon(list);
        Query query = new Query(Criteria.where("organId").is(organId));
        if(mongoTemplate.exists(query, OrganScopeEntity.class)){
            //如果存在，更新
            Update update = new Update().set("geoJsonPolygon", geoJsonPolygon);
            mongoTemplate.updateFirst(query,update,OrganScopeEntity.class);
        }else{
            //如果不存在，存储
            OrganScopeEntity organScopeEntity = OrganScopeEntity.builder()
                    .organId(organId).geoJsonPolygon(geoJsonPolygon).build();
            mongoTemplate.insert(organScopeEntity);
        }
    }

    @Override
    public void deleteOrganScope(Long id) {
        Query query = new Query(Criteria.where("organId").is(id));
        mongoTemplate.remove(query,OrganScopeEntity.class);
    }

    @Override
    public OrganScopeDTO getOrganByCoordinate(Double longitude, Double latitude) {
        //1,根据坐标取交集得到机构列表
        Point point = new Point(longitude, latitude);
        GeoJsonPoint geoJsonPoint = new GeoJsonPoint(point);
        Query query = new Query(Criteria.where("geoJsonPolygon").intersects(geoJsonPoint));
        OrganScopeEntity organScope = mongoTemplate.findOne(query, OrganScopeEntity.class);
        //2,然后想办法返回这个机构左边
        if(ObjectUtil.isEmpty(organScope)){
            return null;
        }
        Long organId = organScope.getOrganId();
        return OrganScopeDTO.builder().id(organId).build();
    }
}
