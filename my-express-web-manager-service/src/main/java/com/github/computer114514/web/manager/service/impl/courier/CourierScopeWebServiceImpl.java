package com.github.computer114514.web.manager.service.impl.courier;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.CoordinateDTO;

import com.github.computer114514.scope.api.feign.CourierScopeFeign;
import com.github.computer114514.scope.api.feign.OrganScopeFeign;
import com.github.computer114514.scope.domain.dto.CourierScopeDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeSaveDTO;
import com.github.computer114514.web.manager.service.courier.CourierScopeService;
import com.github.computer114514.web.manager.vo.mongo.CourierScopeSaveVO;
import com.github.computer114514.web.manager.vo.mongo.CourierScopeVO;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Service;
import org.springframework.data.mongodb.core.geo.GeoJsonPoint;
import java.util.Collections;
import java.util.List;

@Service
public class CourierScopeWebServiceImpl implements CourierScopeService {
    @Resource
    private CourierScopeFeign courierScopeFeign;

    @Override
    public void save(CourierScopeSaveVO courierScopeSaveVO) {
        CourierScopeSaveDTO courierScopeSaveDTO = BeanUtil.copyProperties(courierScopeSaveVO, CourierScopeSaveDTO.class);
        courierScopeFeign.save(courierScopeSaveDTO);
    }

    @Override
    public CourierScopeVO getByCourierId(Long courierId) {
        //反请求获取作业范围
        CourierScopeDTO courierScopeDTO= courierScopeFeign.getByCourierId(courierId);

        CourierScopeVO courierScopeVO = BeanUtil.copyProperties(courierScopeDTO, CourierScopeVO.class);
        if(ObjectUtil.isNotEmpty(courierScopeDTO.getGeoJsonPolygon())){
            List<CoordinateDTO> list = courierScopeDTO.getGeoJsonPolygon().getCoordinates().get(0).getCoordinates().stream()
                    .map(one -> CoordinateDTO.builder().longitude(one.getX()).latitude(one.getY()).build()).toList();
            courierScopeVO.setCoordinateList(list);
        }

        courierScopeVO.setCourierId(courierId);
        return courierScopeVO;
    }

    @Override
    public void deleteByCourierID(Long courierId) {
        courierScopeFeign.deleteByCourierID(courierId);
    }
}
