package com.github.computer114514.web.manager.vo.truck;

import com.baomidou.mybatisplus.annotation.*;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data
public class TruckCreateVO {



    /**
     * 车牌号
     * &#064;NotBlank:  不能为 null，且去除首尾空格后长度必须大于 0
     * &#064;Size:  限制长度，中国车牌一般 7-8 位，这里放宽到 20 防止特殊车牌
     */
    @NotBlank(message = "车牌号不能为空")
    @Size(min = 7, max = 20, message = "车牌号长度必须在 7 到 20 个字符之间")
    @Schema(description = "车牌号",example = "苏F123456")
    private String number;

    /**
     * 车辆类型
     * @NotNull: 不能为 null (注意：对于枚举和基本类型包装类，用 @NotNull 而不是 @NotBlank)
     */
    @NotNull(message = "车辆类型不能为空")
    @Schema(description = "车辆类型",example = "轻卡")
    private TruckTypeEnum type;

    /**
     * 最大载重(吨)
     * @Positive: 必须是正数（大于 0），不能为 null 或负数
     */
    @NotNull(message = "最大载重不能为空")
    @Positive(message = "最大载重必须大于 0")
    @Schema(description = "最大载重",example = "1000000")
    private Integer weight;

    /**
     * 所属机构/网点 ID
     */
    @NotNull(message = "所属机构ID不能为空")
    @Schema(description = "所属机构ID",example = "2068882907082412035")
    private Long organId;

    @NotNull(message = "状态不能为空")
    @Schema(description = "状态",example = "待调度")
    private TruckStatusEnum status;
    /**
     * 车厢体积(立方米)
     */
    @NotNull(message = "车厢体积不能为空")
    @Positive(message = "车厢体积必须大于 0")
    @Schema(description = "车厢体积",example = "1000000")
    private Integer volume;



}
