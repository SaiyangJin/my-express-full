package com.github.computer114514.web.manager.vo.truck; // 包名请根据实际调整

import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import com.github.computer114514.web.manager.vo.organ.OrganInfoVO;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TruckVO {
    private Long id;

    private String number;

    private TruckTypeEnum type;

    private Integer weight;

    private OrganInfoVO organInfoVO;

    private Integer volume;

    private Long nextOrganId;

    private TruckStatusEnum status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}