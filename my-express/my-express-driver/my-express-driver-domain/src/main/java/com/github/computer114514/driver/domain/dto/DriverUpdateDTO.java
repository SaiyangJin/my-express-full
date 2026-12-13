package com.github.computer114514.driver.domain.dto;

import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder // ⭐ 补上
@NoArgsConstructor // ⭐ 补上
@AllArgsConstructor // ⭐ 补上
public class DriverUpdateDTO {

    @NotNull(message = "司机ID不能为空")
    private Long id;

    @NotBlank(message = "司机姓名不能为空")
    private String name;

    @NotNull(message = "所属机构ID不能为空")
    private Long organId;

    private DriverStatusEnum status; // 状态可以为空（不修改）

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;
}