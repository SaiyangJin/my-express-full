package com.github.computer114514.dto.manager.courier;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierUpdateDTO {
    @NotNull(message = "id不能为空")
    private Long id;
    @NotNull(message = "请选择所属机构")
    private Long organBid;
    @NotBlank(message = "请输入姓名")
    @Size(min = 2,max=20,message = "名字长度错误!")
    private String name;
    @NotBlank(message = "请输入手机号")
    @Pattern(regexp = "^1[3-9]\\d{9}$",message = "请输入正确的手机号")
    private String phone;

    private String appImage;
}
