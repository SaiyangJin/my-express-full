package com.github.computer114514.dto.courier;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 快递员任务dto，创建任务时可以用
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CourierTaskDTO {
    @NotBlank(message="客户姓名不能为空")
    private String name;
    @NotBlank(message="订单id不能为空")
    private String orderId;
    @NotBlank(message="客户手机不能为空")
    private String phone;
    @NotBlank(message="客户地址不能为空")
    private String address;
    @NotBlank(message="货物信息不能为空")
    private String itemInfo;
    @NotNull(message="客户坐标不能为空")
    private Double longitude;
    @NotNull(message="客户坐标不能为空")
    private Double latitude;
}
