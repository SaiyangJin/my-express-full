package com.github.computer114514.base.domain.dto;

import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class TruckDTO {
    private Long id;

    private String number;

    private TruckTypeEnum type;

    private Long organId;

    private Double weight;

    private Double volume;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
