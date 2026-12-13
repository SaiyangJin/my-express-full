package com.github.computer114514.courier.domain.dto.task;

import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DispatchTaskMsgDTO {

    @NotBlank(message = "联系人姓名不能为空")
    private String name;

    @NotBlank(message = "订单ID不能为空")
    private String orderId;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotBlank(message = "地址不能为空")
    private String address;

    private String itemInfo; // 物品信息，可以为空

    @NotNull(message = "经度不能为空")
    private Double longitude;

    @NotNull(message = "纬度不能为空")
    private Double latitude;

    @NotNull(message = "任务类型不能为空")
    private CourierTaskTypeEnum taskType;

    @Min(value = 0, message = "预估重量不能为负数")
    private Integer estimateWeight;

    @Min(value = 0, message = "预估体积不能为负数")
    private Integer estimateVolume;
}