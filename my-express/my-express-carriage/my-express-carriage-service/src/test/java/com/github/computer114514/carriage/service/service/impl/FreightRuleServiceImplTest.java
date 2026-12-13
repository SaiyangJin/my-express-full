package com.github.computer114514.carriage.service.service.impl;

import com.github.computer114514.carriage.domain.dto.FreightRuleDTO;
import com.github.computer114514.carriage.domain.enums.FreightRuleTypeEnum;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
class FreightRuleServiceImplTest {

    @Test
    void getCarriage() {
        FreightRuleServiceImpl freightRuleService = new FreightRuleServiceImpl();
        FreightRuleDTO carriage = freightRuleService.getCarriage(FreightRuleTypeEnum.CITY);
    }
}