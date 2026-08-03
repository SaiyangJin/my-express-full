package com.github.computer114514.transport.service.service;


import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.transport.domain.dto.AmapGeoCodeResult;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

/**
 * 高德服务类
 */

public interface MapService {
    /**
     * 把地址地理编码转化为可读的数据
     * @param address
     */
    AmapGeoCodeResult geoCode(String address);

    List<CoordinateDTO> driverRoutePlan(@NotEmpty(message = "途径坐标不能为空！") List<CoordinateDTO> list);
}
