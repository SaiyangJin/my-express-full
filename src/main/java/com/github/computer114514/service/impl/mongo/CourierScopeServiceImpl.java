package com.github.computer114514.service.impl.mongo;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.domian.entity.CourierEntity;
import com.github.computer114514.domian.entity.mongo.CourierScopeEntity;
import com.github.computer114514.dto.mongo.CourierScopeSaveDTO;
import com.github.computer114514.dto.mongo.CourierScopeDTO;
import com.github.computer114514.mapper.mongoRepository.CourierScopeRepository;
import com.github.computer114514.service.CourierService;
import com.github.computer114514.service.mongo.CourierScopeService;
import com.github.computer114514.vo.mongo.CourierScopeVO;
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
import java.util.Collections;
import java.util.List;

@Service
public class CourierScopeServiceImpl implements CourierScopeService {
    @Autowired
    private CourierScopeRepository courierScopeRepository;
    @Resource
    private CourierService courierService;
    @Resource
    private MongoTemplate mongoTemplate;

    @Override
    public void save(CourierScopeSaveDTO courierScopeSaveDTO) {
        //1，处理前端的coordinateList
        Long courierId = courierScopeSaveDTO.getCourierId();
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
        CourierEntity courierEntity = courierService.getById(courierId);
        String name = courierEntity.getName();
        courierEntity.setName(name);
        CourierScopeVO courierScopeVO = getByCourierId(courierId);
            if(CollUtil.isEmpty(courierScopeVO.getCoordinateList())){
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
    public List<CourierScopeEntity> findAll() {
        return courierScopeRepository.findAll();
    }

    @Override
    public CourierScopeEntity findOne(String id) {
        return courierScopeRepository.findById(id).orElse(null);
    }

    @Override
    public CourierScopeEntity findOneByCourierId(Long courierId) {
        return mongoTemplate.findOne(new Query(Criteria.where("courierId").is(courierId)), CourierScopeEntity.class);
    }

    @Override
    public CourierScopeVO getByCourierId(Long courierId) {

        //1,通过id得到快递员，和他的作业范围数据
        CourierScopeEntity courierScopeEntity = findOneByCourierId(courierId);
        if(courierScopeEntity==null){
            return CourierScopeVO.builder().courierId(courierId).coordinateList(Collections.emptyList()).build();
        }
        //2,处理数据到dto
        CourierScopeDTO courierScopeDTO = BeanUtil.copyProperties(courierScopeEntity, CourierScopeDTO.class);
        //这边封装vo，因为前端需要纯粹的坐标列表
        CourierScopeVO courierScopeVO = BeanUtil.copyProperties(courierScopeDTO, CourierScopeVO.class);
        //ok，终于复原成功
        List<CoordinateDTO> list = courierScopeDTO.getGeoJsonPolygon().getCoordinates().get(0).getCoordinates().stream()
                .map(one -> CoordinateDTO.builder().longitude(one.getX()).latitude(one.getY()).build()).toList();
        courierScopeVO.setCoordinateList(list);

        courierScopeVO.setCourierId(courierId);
        return courierScopeVO;
    }

    @Override
    public void deleteByCourierID(Long courierId) {
        CourierScopeEntity courierScopeEntity = findOneByCourierId(courierId);
        if(courierScopeEntity==null){
            return;
        }
        Query query = new Query(Criteria.where("courierId").is(courierId));
        //目前更新这一个字段
        mongoTemplate.remove(query,CourierScopeEntity.class);}

    @Override
    public List<CourierScopeEntity> findCourierByPoint(Double longitude, Double latitude) {
        //1,构建point点
        GeoJsonPoint point = new GeoJsonPoint(longitude, latitude);
        //2,mongo查询
        Query query = new Query(Criteria.where("geoJsonPolygon").intersects(point));
        //3,返回结构
        return mongoTemplate.find(query, CourierScopeEntity.class);
    }
}
