package com.github.computer114514.carriage.domain.dto;

import com.github.computer114514.carriage.domain.enums.FreightRuleTypeEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class FreightRuleDTO {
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
}
