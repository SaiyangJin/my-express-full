package com.github.computer114514.scope.service.service;

import com.github.computer114514.scope.domain.dto.CourierScopeDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeQueryDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeSaveDTO;

import java.util.List;

public interface CourierScopeService {
    void save(CourierScopeSaveDTO courierScopeSaveDTO);

    CourierScopeQueryDTO getByCourierId(Long id);

    void deleteByCourierID(Long id);

    /**
     * 通过point获取到相关区域的快递员
     *
     * @param longitude
     * @param latitude
     * @return
     */
    List<CourierScopeQueryDTO> findCourierByPoint(Double longitude, Double latitude);
}
