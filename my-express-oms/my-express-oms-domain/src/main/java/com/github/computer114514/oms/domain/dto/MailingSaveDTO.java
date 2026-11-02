package com.github.computer114514.oms.domain.dto;

import io.swagger.v3.oas.annotations.media.Schema; // ⭐ 引入 SpringDoc Schema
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
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "邮寄订单保存请求DTO") // ⭐ 类级别描述
public class MailingSaveDTO {

    @NotBlank(message = "寄件人姓名不能为空")
    @Schema(description = "寄件人姓名", example = "张三")
    private String senderName;

    @NotNull(message = "用户Id异常!")
    @Schema(description = "用户ID", example = "121231122332123") // ⭐ 指定你要求的示例值
    private Long userId;

    @NotBlank(message = "寄件人手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "寄件人手机号格式不正确")
    @Schema(description = "寄件人手机号", example = "13800138000")
    private String senderPhone;

    @NotBlank(message = "寄件人地址不能为空")
    @Schema(description = "寄件人详细地址", example = "江苏省南京市栖霞区仙林大道163号")
    private String senderAddress;

    @NotBlank(message = "收件人姓名不能为空")
    @Schema(description = "收件人姓名", example = "李四")
    private String receiverName;

    @NotBlank(message = "收件人手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "收件人手机号格式不正确")
    @Schema(description = "收件人手机号", example = "13900139000")
    private String receiverPhone;

    @NotBlank(message = "收件人地址不能为空")
    @Schema(description = "收件人详细地址", example = "北京市海淀区中关村大街1号")
    private String receiverAddress;

    @Schema(description = "物品信息（可选）", example = "笔记本电脑一台，含原装充电器")
    private String itemInfo;

    @Min(value = 0, message = "重量不能为负数")
    @Schema(description = "预估重量(g)，0或空表示未知", example = "1500")
    private Integer weight;

    @Min(value = 0, message = "体积不能为负数")
    @Schema(description = "预估体积(cm³)，0或空表示未知", example = "5000")
    private Integer volume;
}