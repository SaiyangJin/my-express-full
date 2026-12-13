package com.github.computer114514.courier.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CourierTaskDispatchVO {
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
    @NotBlank(message = "物品重量不能为空")
    @Size(min = 1,max=99999999,message = "请输入支持的重量!")
    private Integer weight;
    @NotBlank(message = "物品体积不能为空")
    @Size(min = 1,max=99999999,message = "请输入支持的体积!")
    private Integer volume;
}
