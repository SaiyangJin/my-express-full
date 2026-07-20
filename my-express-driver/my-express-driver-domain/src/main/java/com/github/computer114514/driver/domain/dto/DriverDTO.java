package com.github.computer114514.driver.domain.dto;

import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class DriverDTO {
    private Long id;

    private String name;

    private Long organId; // 所属机构

    private DriverStatusEnum status;

    private String phone;

    private String account;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
