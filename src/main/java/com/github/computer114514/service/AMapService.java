package com.github.computer114514.service;

import com.github.computer114514.dto.AMap.AmapGeoCodeResult;

/**
 * 高德服务类
 */
public interface AMapService {
    /**
     * 把地址地理编码转化为可读的数据
     * @param address
     */
    AmapGeoCodeResult geoCode(String address);
}
