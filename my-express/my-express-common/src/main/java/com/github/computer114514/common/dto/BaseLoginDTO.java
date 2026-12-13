package com.github.computer114514.common.dto;

//import jakarta.validation.constraints.NotBlank;
//import jakarta.validation.constraints.NotNull;
//import jakarta.validation.constraints.Size;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;


@Data
@NoArgsConstructor
@AllArgsConstructor
public class BaseLoginDTO {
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
