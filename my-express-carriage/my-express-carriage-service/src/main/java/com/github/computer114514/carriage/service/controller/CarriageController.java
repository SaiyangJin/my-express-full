package com.github.computer114514.carriage.service.controller;

import com.github.computer114514.carriage.domain.dto.FreightRuleDTO;
import com.github.computer114514.carriage.domain.enums.FreightRuleTypeEnum;
import com.github.computer114514.carriage.service.service.FreightRuleService;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController // ⭐ 必须加，否则不会返回 JSON
@RequestMapping("/carriage")
@Validated // ⭐ 触发简单参数的校验
public class CarriageController {

    @Resource
    private FreightRuleService carriageService; // 注入你的 Service

    /**
     * 根据规则类型获取运费规则
     *
     * @param freightRuleTypeEnum 规则类型枚举
     * @return 运费规则DTO
     */
    @GetMapping("/rule")
    public FreightRuleDTO getCarriage(
            @RequestParam("type")
            @NotNull(message = "规则类型不能为空")
            FreightRuleTypeEnum freightRuleTypeEnum) {
        return carriageService.getCarriage(freightRuleTypeEnum);
    }
}