package com.github.computer114514.courier.domain.dto.task;

import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DispatchTaskMsgDTO {
    private String name;
    private String orderId;
    private String phone;
    private String address;
    private String itemInfo;
    private Double longitude;
    private Double latitude;
    private CourierTaskTypeEnum taskType;
    private Integer estimateWeight;
    private Integer estimateVolume;
}
