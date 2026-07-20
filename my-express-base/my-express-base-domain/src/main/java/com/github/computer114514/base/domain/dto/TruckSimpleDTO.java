package com.github.computer114514.base.domain.dto;

import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class TruckSimpleDTO {
    private Long id;

    private String number;

    private TruckTypeEnum type;

    private Integer weight;

    private Integer volume;

}
