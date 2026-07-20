package com.github.computer114514.driver.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DriverLoginRequestDTO {
    private  String account;
    private String password;
    private String code;
    private String sign;
}
