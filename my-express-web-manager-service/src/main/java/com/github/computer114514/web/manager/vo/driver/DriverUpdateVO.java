package com.github.computer114514.web.manager.vo.driver;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class DriverUpdateVO {
    private Long id;

    private String name;

    private Long organId; // 所属机构

    private String phone;




}
