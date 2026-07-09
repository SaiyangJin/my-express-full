package com.github.computer114514.courier.domain.dto;

import com.github.computer114514.courier.domain.enums.CourierTaskStatusEnum;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;
import lombok.Data;
@Data
@Builder
public class CourierTaskDTO {
    private Long id;
    private CourierTaskTypeEnum taskType;
    private Long courierId;
    private String name;
    private String orderId;
    private String phone;
    private String address;
    private String itemInfo;
    private Double longitude;
    private Double latitude;
    private String credImages;
    private CourierTaskStatusEnum status;
}
