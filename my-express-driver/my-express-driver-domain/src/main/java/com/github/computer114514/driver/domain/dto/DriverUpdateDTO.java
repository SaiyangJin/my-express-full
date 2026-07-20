package com.github.computer114514.driver.domain.dto;

import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import lombok.Data;

@Data
public class DriverUpdateDTO {
    private Long id;

    private String name;

    private Long organId; // 所属机构

    private DriverStatusEnum status;

    private String phone;


}
