package com.github.computer114514.driver.domain.dto;

import lombok.Data;

@Data
public class DriverCreateDTO {

    private String name;

    private Long organId; // 所属机构

    private String phone;

    private String password;
}
