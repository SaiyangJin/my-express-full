package com.github.computer114514.web.manager.vo.truck;

import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
public class TruckUpdateVO {
    private Long id;

    private String number;

    private TruckTypeEnum type;

    private Double weight;

    private Double volume;
}
