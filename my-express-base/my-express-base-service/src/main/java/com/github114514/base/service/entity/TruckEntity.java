package com.github114514.base.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.github.computer114514.base.domain.enums.TruckTypeEnum;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 卡车实体类
 */
@Data
@TableName("truck")
public class TruckEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID) // 使用雪花算法生成
    private Long id;

    /**
     * 车牌号
     */
    private String number;

    /**
     * 车辆类型: 1-微卡, 2-轻卡, 3-中卡, 4-重卡, 5-半挂车
     */
    private TruckTypeEnum type;

    /**
     * 最大载重(吨)
     */
    private Double weight;

    /**
     * 车厢体积(立方米)
     */
    private Double volume;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /**
     * 逻辑删除: 0-未删除, 1-已删除
     * ⭐ @TableLogic 是 MyBatis-Plus 逻辑删除的核心注解
     */
    @TableLogic
    private Integer isDeleted;
}