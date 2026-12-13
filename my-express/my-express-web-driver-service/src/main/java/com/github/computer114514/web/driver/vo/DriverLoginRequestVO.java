package com.github.computer114514.web.driver.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DriverLoginRequestVO {
    @NotBlank(message = "账号不能为空")
    @Size(min = 3,max=20,message = "账号长度错误!")
    /**
     * 账号
     */
    private  String account;
    @NotBlank(message = "密码不能为空")
    /**
     * 密码
     */
    private String password;
    @NotBlank(message="请输入验证码")
    private String code;
    @NotBlank(message="请在app上操作!")
    private String sign;
}
