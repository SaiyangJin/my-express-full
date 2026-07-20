package com.github.computer114514.user.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateAddressBookVO {

    @NotNull(message = "ID不能为空")
    private Long id;

    @NotBlank(message = "姓名不能为空")
    private String name;

    @NotNull(message = "用户Id不能为空")
    private Long userId;

    @NotBlank(message = "详细地址不能为空")
    private String address;

    @NotBlank(message = "手机号不能为空")
    private String phone;

    @NotNull(message = "是否默认不能为空")
    private Integer isDefault;
}