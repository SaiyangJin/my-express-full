package com.github.computer114514.base.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AddressBookDTO {

    private Long id; // 新增时不需要，修改时需要，所以不加 @NotNull

    @NotBlank(message = "联系人姓名不能为空")
    private String name;

    @NotBlank(message = "详细地址不能为空")
    private String address;

    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确") // ⭐ 正则校验 11 位手机号
    private String phone;

    @NotNull(message = "用户ID不能为空")
    private Long userId;

    private Integer isDefault; // 是否默认地址，0-否 1-是，可以为空（默认设为 0）

    private LocalDateTime createTime; // 数据库自动生成，不需要前端传

    private LocalDateTime updateTime; // 数据库自动生成，不需要前端传
}