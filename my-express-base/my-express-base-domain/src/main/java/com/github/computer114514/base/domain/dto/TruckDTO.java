package com.github.computer114514.base.domain.dto;

import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class TruckDTO {

    private Long id; // 新增时不需要，修改时需要，所以不加 @NotNull

    @NotBlank(message = "车牌号不能为空")
    private String number;

    @NotNull(message = "机构ID不能为空")
    private Long organId;

    private Long nextOrganId; // 下一站机构ID，可以为空（没有下一站时）

    @NotNull(message = "车辆类型不能为空")
    private TruckTypeEnum type;

    @NotNull(message = "载重不能为空")
    @Min(value = 1, message = "载重必须大于0")
    private Integer weight;

    @NotNull(message = "容积不能为空")
    @Min(value = 1, message = "容积必须大于0")
    private Integer volume;

    private TruckStatusEnum status; // 状态由 setTruckStatus 接口单独设置，新增时不需要

    private LocalDateTime createTime; // 数据库自动生成，不需要前端传

    private LocalDateTime updateTime; // 数据库自动生成，不需要前端传
}