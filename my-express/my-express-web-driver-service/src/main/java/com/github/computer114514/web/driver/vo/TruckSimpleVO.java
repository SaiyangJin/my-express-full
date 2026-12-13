package com.github.computer114514.web.driver.vo;

import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import lombok.Data;

@Data
public class TruckSimpleVO {
    private Long id;

    private String number;

    private TruckTypeEnum type;

    private Integer weight;

    private Integer volume;
}
