package com.github.computer114514.web.manager.vo.driver;

import com.baomidou.mybatisplus.annotation.*;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.web.manager.vo.organ.OrganInfoVO;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class DriverVO {
    private Long id;

    private String name;

    private OrganInfoVO organInfoVO; // 所属机构

    private DriverStatusEnum status;

    private String phone;

    private String account;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
