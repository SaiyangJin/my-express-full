package com.github.computer114514.base.domain.dto;

import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "车辆信息")
public class TruckDTO {

    @Schema(description = "车辆ID", example = "1")
    private Long id; // 新增时不需要，修改时需要，所以不加 @NotNull

    @NotBlank(message = "车牌号不能为空")
    @Schema(description = "车牌号", example = "苏F123456")
    private String number;

    @NotNull(message = "机构ID不能为空")
    @Schema(description = "所属机构ID", example = "2068882907082412035")
    private Long organId;

    @Schema(description = "下一站机构ID，可为空", example = "2068882907082412036")
    private Long nextOrganId; // 下一站机构ID，可以为空（没有下一站时）

    @NotNull(message = "车辆类型不能为空")
    @Schema(description = "车辆类型", example = "1") // 1: 微卡, 2: 轻卡, 3: 中卡, 4: 重卡, 5: 半挂车
    private TruckTypeEnum type;

    @NotNull(message = "载重不能为空")
    @Min(value = 1, message = "载重必须大于0")
    @Schema(description = "载重", example = "100000")
    private Integer weight;

    @NotNull(message = "容积不能为空")
    @Min(value = 1, message = "容积必须大于0")
    @Schema(description = "容积", example = "500000")
    private Integer volume;

    @Schema(description = "车辆状态", example = "1")
    private TruckStatusEnum status; // 状态由 setTruckStatus 接口单独设置，新增时不需要

    @Schema(description = "创建时间", example = "2026-11-06 12:00:00")
    private LocalDateTime createTime; // 数据库自动生成，不需要前端传

    @Schema(description = "更新时间", example = "2026-11-06 12:00:00")
    private LocalDateTime updateTime; // 数据库自动生成，不需要前端传
}
