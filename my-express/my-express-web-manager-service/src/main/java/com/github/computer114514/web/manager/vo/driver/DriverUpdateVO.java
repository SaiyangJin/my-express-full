package com.github.computer114514.web.manager.vo.driver;

import com.baomidou.mybatisplus.annotation.*;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class DriverUpdateVO {
    private Long id;

    private String name;

    private Long organId; // 所属机构

    private DriverStatusEnum status;

    private String phone;




}
