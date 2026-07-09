package com.github.computer114514.scope.api.feign;

import com.github.computer114514.scope.domain.dto.CourierScopeDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeSaveDTO;
import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface CourierScopeFeign {



    void save(CourierScopeSaveDTO courierScopeSaveDTO);

    CourierScopeDTO getByCourierId(Long id);

    void deleteByCourierID(Long id);

    /**
     * 通过point获取到相关区域的快递员
     *
     * @param longitude
     * @param latitude
     * @return
     */
    List<CourierScopeDTO> findCourierByPoint(Double longitude, Double latitude);
}
