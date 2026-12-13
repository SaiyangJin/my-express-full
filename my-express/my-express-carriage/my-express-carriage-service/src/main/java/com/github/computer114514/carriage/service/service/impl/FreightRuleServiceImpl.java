package com.github.computer114514.carriage.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.carriage.api.feign.CarriageFeign;
import com.github.computer114514.carriage.domain.dto.FreightRuleDTO;
import com.github.computer114514.carriage.domain.enums.FreightRuleTypeEnum;
import com.github.computer114514.carriage.service.entity.FreightRuleEntity;
import com.github.computer114514.carriage.service.mapper.FreightRuleMapper;
import com.github.computer114514.carriage.service.service.FreightRuleService;
import com.github.computer114514.common.exception.MyException;
import org.springframework.stereotype.Service;

@Service
public class FreightRuleServiceImpl extends ServiceImpl<FreightRuleMapper, FreightRuleEntity>implements FreightRuleService {
    @Override
    public FreightRuleDTO getCarriage(FreightRuleTypeEnum freightRuleTypeEnum) {
        try {
            FreightRuleEntity freightRuleEntity = lambdaQuery()
                    .eq(FreightRuleEntity::getRuleType, freightRuleTypeEnum.getCode())
                    .last("limit 1")
                    .one();
            return BeanUtil.copyProperties(freightRuleEntity, FreightRuleDTO.class);
        } catch (Exception e) {
            throw new MyException("获取运费规则失败。",e);
        }
    }
}
