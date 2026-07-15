package com.github.computer114514.domain.dto;

import lombok.Data;

import java.time.LocalDateTime;
@Data
public class DriverDTO {
    private Long id;

    private String name;

    private Long organId; // 所属机构

    private String phone;

    private String account;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
