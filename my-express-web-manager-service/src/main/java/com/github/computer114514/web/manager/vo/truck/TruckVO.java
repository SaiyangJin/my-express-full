package com.github.computer114514.web.manager.vo.truck;

import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class TruckVO {
    private Long id;

    private String number;

    private TruckTypeEnum type;

    private Double weight;

    private Double volume;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
