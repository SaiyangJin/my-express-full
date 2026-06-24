package com.github.computer114514.dto.manager.organ;

import lombok.Data;

@Data
public class OrganDTO {
    private Long id;
    private String name;
    private double latitude;//纬度
    private double longitude;//经度
    private Long parentId;
    /**
     * 1,2,3表示otc，ttc，agency
     */
    private Integer type;

}
