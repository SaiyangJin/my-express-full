package com.github.computer114514.scope.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.CoordinateDTO;

import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.courier.domain.dto.courier.CourierDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeQueryDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeSaveDTO;
import com.github.computer114514.scope.service.convert.ScopeConverter;
import com.github.computer114514.scope.service.entity.CourierScopeEntity;
import com.github.computer114514.scope.service.repository.CourierScopeRepository;
import com.github.computer114514.scope.service.service.CourierScopeService;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;

import java.util.List;

@Service
public class CourierScopeServiceImpl implements CourierScopeService {
    @Resource
    private CourierFeign courierFeign;
    @Resource
    private MongoTemplate mongoTemplate;
    @Resource
    private CourierScopeRepository courierScopeRepository;
    @Autowired
    private ScopeConverter scopeConverter;

    @Override
    public void save(CourierScopeSaveDTO courierScopeSaveDTO) {
        //1，处理前端的coordinateList
        Long courierId = courierScopeSaveDTO.getId();
        List<CoordinateDTO> coordinateList = courierScopeSaveDTO.getCoordinateList();
        //2,转化为list<Point>
        List<Point> list = coordinateList.stream().map(one -> new Point(one.getLongitude(), one.getLatitude()))
                .toList();
        //3,构建geoJsonPolygon
        GeoJsonPolygon geoJsonPolygon = new GeoJsonPolygon(list);
        //4，构建courierScopeDTO？
        CourierScopeDTO courierScopeDTO = CourierScopeDTO.builder()
                .courierId(courierId)
                .geoJsonPolygon(geoJsonPolygon).build();

        CourierScopeEntity courierScopeEntity = BeanUtil.copyProperties(courierScopeDTO, CourierScopeEntity.class);
        //判断是更新or新增
        CourierDTO courierDTO = courierFeign.getByCourierId(courierId);

        String name = courierDTO.getName();
        courierDTO.setName(name);

//        CourierScopeVO courierScopeVO = BeanUtil.copyProperties(courierScopeDTO, CourierScopeVO.class);
//        //ok，终于复原成功
//        List<CoordinateDTO> list = courierScopeDTO.getGeoJsonPolygon().getCoordinates().get(0).getCoordinates().stream()
//                .map(one -> CoordinateDTO.builder().longitude(one.getX()).latitude(one.getY()).build()).toList();
//        courierScopeVO.setCoordinateList(list);
//
//        courierScopeVO.setCourierId(courierId);
//        return courierScopeVO;

            if(CollUtil.isEmpty(getByCourierId(courierId).getCoordinateList())){
                //新增
                courierScopeRepository.insert(courierScopeEntity);
            }else{
                //更新
                Query query = new Query(Criteria.where("courierId").is(courierId));
                //目前更新这一个字段
                Update update = new Update().set("geoJsonPolygon", geoJsonPolygon);
                mongoTemplate.updateFirst(query,update,CourierScopeEntity.class);
            }
            //不需要try-catch，因为如果失败，直接抛全局了。
    }

    @Override
    public CourierScopeQueryDTO getByCourierId(Long courierId) {

        //1,通过id得到快递员，和他的作业范围数据
        CourierScopeEntity courierScopeEntity = findOneByCourierId(courierId);
        if(courierScopeEntity==null){
            return CourierScopeQueryDTO.builder().courierId(courierId).coordinateList(ListUtil.empty()).build();
        }
        //2,处理数据到dto
        CourierScopeQueryDTO courierScopeQueryDTO = BeanUtil.copyProperties(courierScopeEntity, CourierScopeQueryDTO.class);
        //3,处理list
        GeoJsonPolygon geoJsonPolygon = courierScopeEntity.getGeoJsonPolygon();
        if(ObjectUtil.isNotEmpty(geoJsonPolygon)){
            List<CoordinateDTO> list = scopeConverter.toCoordinateList(geoJsonPolygon);
            courierScopeQueryDTO.setCoordinateList(list);
        }
        return courierScopeQueryDTO;
        //这边封装vo，因为前端需要纯粹的坐标列表
    }

    @Override
    public void deleteByCourierID(Long courierId) {
        CourierScopeEntity courierScopeEntity = findOneByCourierId(courierId);
        if(courierScopeEntity==null){
            return;
        }
        Query query = new Query(Criteria.where("courierId").is(courierId));
        //目前更新这一个字段
        mongoTemplate.remove(query, CourierScopeEntity.class);}


    @Override
    public List<CourierScopeQueryDTO> findCourierByPoint(Double longitude, Double latitude) {
        //1,构建point点
        GeoJsonPoint point = new GeoJsonPoint(longitude, latitude);
        //2,mongo查询
        Query query = new Query(Criteria.where("geoJsonPolygon").intersects(point));
        //3,返回结构
        return mongoTemplate.find(query, CourierScopeEntity.class).stream()
                .map(courierScopeEntity ->{
                    CourierScopeQueryDTO courierScopeQueryDTO = BeanUtil.copyProperties(courierScopeEntity, CourierScopeQueryDTO.class);
                    courierScopeQueryDTO.setCoordinateList(courierScopeEntity.getGeoJsonPolygon().getPoints().stream().map(
                            one->{
                                CoordinateDTO coordinateDTO = new CoordinateDTO();
                                coordinateDTO.setLatitude(one.getY());
                                coordinateDTO.setLongitude(one.getX());
                                return coordinateDTO;
                            }
                    ).toList());
                    return courierScopeQueryDTO;
                }).toList();
    }

    public List<CourierScopeEntity> findAll() {
        return courierScopeRepository.findAll();
    }

    public CourierScopeEntity findOne(String id) {
        return courierScopeRepository.findById(id).orElse(null);
    }

    public CourierScopeEntity findOneByCourierId(Long courierId) {
        CourierScopeEntity courier = mongoTemplate.findOne(new Query(Criteria.where("courierId").is(courierId)), CourierScopeEntity.class);
        return courier;
    }
}
