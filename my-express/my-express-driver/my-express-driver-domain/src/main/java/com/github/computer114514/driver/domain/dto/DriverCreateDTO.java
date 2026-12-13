package com.github.computer114514.driver.domain.dto;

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
@AllArgsConstructor
public class DriverCreateDTO {

    @NotBlank(message = "司机姓名不能为空")
    private String name;

    @NotNull(message = "所属机构ID不能为空")
    private Long organId;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    @NotBlank(message = "密码不能为空")
    private String password;
}