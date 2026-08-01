package com.github.computer114514.user.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class MailingSaveVO {
    @NotNull(message = "用户Id异常!")
    private Long userId;
    @NotBlank(message = "发件人姓名不能为空")
    private String senderName;
    @NotBlank(message = "发件人手机号不能为空")
//    @Pattern(regexp = "^1[3-9]\\\\d{9}$",message = "手机号错误!")
    private String senderPhone;
    @NotBlank(message = "发件地址不能为空")
    @Pattern(
            regexp = "^(?:[\\u4e00-\\u9fa5]{2,8}(?:省|自治区))?[\\u4e00-\\u9fa5]{2,8}(?:市|地区|自治州|盟|区)[\\u4e00-\\u9fa5]{2,8}[区县市旗]?[\\u4e00-\\u9fa5a-zA-Z0-9\\-]{2,50}$",
            message = "请输入有效的中国大陆地址（至少包含市区及详细地址）"
    )

    private String senderAddress;
    @NotBlank(message = "收件人姓名不能为空")
    private String receiverName;
    @NotBlank(message = "收件人手机不能为空")
    private String receiverPhone;
    @NotBlank(message = "收件地址不能为空")
    private String receiverAddress;
    @NotBlank(message = "物品信息不能为空")
    private String itemInfo;
    @NotNull(message = "物品重量不能为空")
    private Integer weight;
    @NotNull(message = "物品体积不能为空")
    private Integer volume;
}
