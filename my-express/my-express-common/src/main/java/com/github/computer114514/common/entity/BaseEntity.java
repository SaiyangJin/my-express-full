package com.github.computer114514.common.entity;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class BaseEntity {
    public LocalDateTime createTime;

    public LocalDateTime updateTime;

}
