package com.github.computer114514.transport.domain.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;

@Data
public class AmapGeoCodeResult {
    /** 国家，国内默认"中国" */
    private String country;

    /** 省份（直辖市也在此字段） */
    private String province;

    /** 城市（直辖市时可能与province相同） */
    private String city;

    /** 城市编码，如 010 */
    @JsonProperty("citycode")
    private String cityCode;

    /** 区/县 */
    private String district;

    /** 街道 */
    private String street;

    /** 门牌号 */
    private String number;

    /** 行政区划编码，如 110101 */
    @JsonProperty("adcode")
    private String adCode;

    /** 坐标 "经度,纬度"，如 "116.397428,39.90923" */
    private String location;

    /** 匹配级别：省/市/区县/街道/门牌/兴趣点等 */
    private String level;

    // ========== 便捷方法 ==========

    /**
     * 获取经度
     */
    public BigDecimal getLongitude() {
        if (location == null || !location.contains(",")) return null;
        try {
            return new BigDecimal(location.split(",")[0]);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 获取纬度
     */
    public BigDecimal getLatitude() {
        if (location == null || !location.contains(",")) return null;
        try {
            return new BigDecimal(location.split(",")[1]);
        } catch (Exception e) {
            return null;
        }
    }

    /**
     * 拼接完整结构化地址
     */
    public String getFullAddress() {
        StringBuilder sb = new StringBuilder();
        if (province != null) sb.append(province);
        if (city != null && !city.equals(province)) sb.append(city);
        if (district != null) sb.append(district);
        if (street != null) sb.append(street);
        if (number != null) sb.append(number);
        return sb.toString();
    }


}
