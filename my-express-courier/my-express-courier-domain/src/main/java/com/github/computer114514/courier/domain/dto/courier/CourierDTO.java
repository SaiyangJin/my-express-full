package com.github.computer114514.courier.domain.dto.courier;

import com.github.computer114514.courier.domain.enums.CourierOnDutyEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierDTO {
    private Long id;

    private Long organBid;

    private String account;

    private CourierOnDutyEnum courierOnDutyEnum;

    private String name;

    private String phone;

    private Integer status;

    private String appImage;

}
