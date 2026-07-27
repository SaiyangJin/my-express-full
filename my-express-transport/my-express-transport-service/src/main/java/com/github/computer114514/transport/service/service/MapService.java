package com.github.computer114514.transport.service.service;


import com.github.computer114514.transport.domain.dto.AmapGeoCodeResult;

/**
 * 高德服务类
 */

public interface MapService {
    /**
     * 把地址地理编码转化为可读的数据
     * @param address
     */
    AmapGeoCodeResult geoCode(String address);
}
