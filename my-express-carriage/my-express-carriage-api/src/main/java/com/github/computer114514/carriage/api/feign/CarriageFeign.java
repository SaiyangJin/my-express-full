package com.github.computer114514.carriage.api.feign;

import com.github.computer114514.carriage.domain.dto.FreightRuleDTO;
import com.github.computer114514.carriage.domain.enums.FreightRuleTypeEnum;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "carriage-service") // ⭐ 替换成你实际注册在 Nacos 上的服务名
public interface CarriageFeign {

    /**
     * 根据规则类型获取运费规则
     *
     * @param freightRuleTypeEnum 规则类型枚举
     * @return 运费规则DTO
     */
    @GetMapping("/carriage/rule")
    FreightRuleDTO getCarriage(@RequestParam("type") FreightRuleTypeEnum freightRuleTypeEnum);
}