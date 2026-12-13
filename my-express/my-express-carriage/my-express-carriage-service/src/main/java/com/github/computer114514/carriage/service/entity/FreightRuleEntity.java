package com.github.computer114514.carriage.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.computer114514.carriage.domain.enums.FreightRuleTypeEnum;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 物流运费计费规则实体类
 */
@Data
@TableName("freight_rule")
public class FreightRuleEntity {

    /**
     * 主键ID
     */
    @TableId(type = IdType.ASSIGN_ID) // 推荐使用雪花算法ID，或者 AUTO
    private Long id;

    /**
     * 策略类型: 1-同城, 2-省内, 3-跨省
     */
    private FreightRuleTypeEnum ruleType;

    /**
     * 轻抛系数 (例如: 6000)
     */
    private Integer coefficient;

    /**
     * 首重重量, 单位: 克(g)
     */
    private Integer firstWeight;

    /**
     * 首重价格, 单位: 分
     */
    private Integer firstPrice;

    /**
     * 续重步长, 单位: 克(g)
     */
    private Integer additionalWeight;

    /**
     * 续重价格, 单位: 分
     */
    private Integer additionalPrice;

    /**
     * 创建时间
     */
    private LocalDateTime createdTime;

    /**
     * 更新时间
     */
    private LocalDateTime updatedTime;

    /**
     * 逻辑删除标识
     */
    @TableLogic
    private Integer isDeleted;
}