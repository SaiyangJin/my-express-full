package com.github.computer114514.vo.manager.courier;

import com.baomidou.mybatisplus.annotation.*;
import com.github.computer114514.enums.courierEnd.CourierOnDutyEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CourierVO {
    private Long id;

    private OrganInfoVO organInfoVO;

    private Integer onDuty;

    private String account;

    private String name;

    private String phone;

    private Integer status;

    private String appImage;
}
