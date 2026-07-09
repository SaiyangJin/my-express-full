package com.github.computer114514.organ.domain.dto;

import lombok.Data;

@Data
public class BaseNodeDTO {
    private String name;
    private Long bid;
    private double latitude;//纬度
    private double longitude;//经度
    private Long parentId;
}
