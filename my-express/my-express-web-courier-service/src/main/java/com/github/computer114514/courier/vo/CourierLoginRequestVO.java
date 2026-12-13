package com.github.computer114514.courier.vo;

import io.swagger.v3.oas.annotations.media.Schema;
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
    @Schema(example = "my_J4T8Ve")
    private  String account;
    @NotBlank(message = "密码不能为空")
    /**
     * 密码
     */
    @Schema(example = "123456")
    private String password;
}
