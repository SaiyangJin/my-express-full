package com.github.computer114514.oms.domain.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor // ⭐ 补上，框架反序列化需要
@AllArgsConstructor // ⭐ 补上
public class MailingSaveDTO {

    @NotBlank(message = "寄件人姓名不能为空")
    private String senderName;

    @NotNull(message = "用户Id异常!")
    private Long userId;

    @NotBlank(message = "寄件人手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "寄件人手机号格式不正确")
    private String senderPhone;

    @NotBlank(message = "寄件人地址不能为空")
    private String senderAddress;

    @NotBlank(message = "收件人姓名不能为空")
    private String receiverName;

    @NotBlank(message = "收件人手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "收件人手机号格式不正确")
    private String receiverPhone;

    @NotBlank(message = "收件人地址不能为空")
    private String receiverAddress;

    private String itemInfo; // 物品信息，可以为空

    @Min(value = 0, message = "重量不能为负数")
    private Integer weight; // 预估重量，可以为空或0

    @Min(value = 0, message = "体积不能为负数")
    private Integer volume; // 预估体积，可以为空或0
}