package com.github.computer114514.courier.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CourierLoginRequestVO {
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
}
