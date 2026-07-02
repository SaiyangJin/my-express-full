package com.github.computer114514.service.mongo;

import com.github.computer114514.domian.entity.mongo.CourierScopeEntity;
import com.github.computer114514.dto.mongo.CourierScopeSaveDTO;
import com.github.computer114514.vo.mongo.CourierScopeVO;

import java.util.List;

public interface CourierScopeService {
    void save(CourierScopeSaveDTO courierScopeSaveDTO);

    List<CourierScopeEntity> findAll();

    CourierScopeEntity findOne(String id);

    CourierScopeEntity findOneByCourierId(Long courierId);


    CourierScopeVO getByCourierId(Long id);

    void deleteByCourierID(Long id);

    /**
     * 通过point获取到相关区域的快递员
     *
     * @param longitude
     * @param latitude
     * @return
     */
    List<CourierScopeEntity> findCourierByPoint(Double longitude, Double latitude);
}
