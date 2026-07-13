package com.github.computer114514.courier.domain.dto.task;

import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DispatchTaskMsgDTO {
    private String name;
    private String orderId;
    private String phone;
    private String address;
    private String itemInfo;
    private Double longitude;
    private Double latitude;
    private CourierTaskTypeEnum taskType;
}
