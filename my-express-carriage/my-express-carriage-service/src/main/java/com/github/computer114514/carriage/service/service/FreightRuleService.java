package com.github.computer114514.carriage.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.carriage.domain.dto.FreightRuleDTO;
import com.github.computer114514.carriage.domain.enums.FreightRuleTypeEnum;
import com.github.computer114514.carriage.service.entity.FreightRuleEntity;

public interface FreightRuleService extends IService<FreightRuleEntity> {
     FreightRuleDTO getCarriage(FreightRuleTypeEnum freightRuleTypeEnum);

}
