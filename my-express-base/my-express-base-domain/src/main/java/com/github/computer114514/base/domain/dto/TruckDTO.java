package com.github.computer114514.base.domain.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class TruckDTO {

    private Long id;

    private String number;

    private Long organId;

    private Long nextOrganId;

    private TruckTypeEnum type;

    private Integer weight;

    private Integer volume;

    private TruckStatusEnum status;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;

}
