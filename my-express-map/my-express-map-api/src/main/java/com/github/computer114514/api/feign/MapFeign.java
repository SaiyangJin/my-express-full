package com.github.computer114514.api.feign;

import com.github.computer114514.dto.AmapGeoCodeResult;

/**
 * 高德服务类
 */

public interface MapFeign {
    /**
     * 把地址地理编码转化为可读的数据
     * @param address
     */
    AmapGeoCodeResult geoCode(String address);
}
