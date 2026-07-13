package com.github.computer114514.courier.domain.dto.courier;

import jakarta.validation.constraints.*;
import lombok.*;


@EqualsAndHashCode(callSuper = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierCreateDTO extends CourierBaseSaveDTO {
    @NotBlank(message = "请输入密码")
    private String password;



}
