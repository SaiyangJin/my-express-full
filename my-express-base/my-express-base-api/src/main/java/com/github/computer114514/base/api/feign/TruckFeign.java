package com.github.computer114514.base.api.feign;

import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;

public interface TruckFeign {
    public void createTruck(TruckDTO truckDTO);

    void updateTruck(TruckDTO truckDTO);

    BasePageDTO<TruckDTO> getTruck(BasePageRequestDTO basePageRequestDTO);

    void deleteTruck(Long id);

}
