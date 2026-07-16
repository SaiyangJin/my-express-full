package com.github.computer114514.web.manager.vo.truck;

import com.baomidou.mybatisplus.annotation.*;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
public class TruckCreateVO {


    private String number;

    private TruckTypeEnum type;

    private BigDecimal weight;

    private BigDecimal volume;

}
