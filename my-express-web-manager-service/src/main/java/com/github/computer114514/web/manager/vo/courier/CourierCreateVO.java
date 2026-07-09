package com.github.computer114514.web.manager.vo.courier;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CourierCreateVO {
    @NotNull(message = "请选择所属机构")
    private Long organBid;
    @NotBlank(message = "请输入姓名")
    @Size(min = 2,max=20,message = "名字长度错误!")
    private String name;
    @NotBlank(message = "请输入手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$",message = "请输入正确的手机号")
    private String phone;
    @NotBlank(message = "请输入密码")
    private String password;

    private String appImage;
}
