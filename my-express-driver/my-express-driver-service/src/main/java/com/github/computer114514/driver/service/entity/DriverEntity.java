package com.github.computer114514.driver.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("driver")
public class DriverEntity {
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private String name;

    private Long organId; // 所属机构

    private DriverStatusEnum status;

    private String phone;

    private String account;

    private String password;

    private String salt;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    @TableLogic
    private Integer isDeleted;
}