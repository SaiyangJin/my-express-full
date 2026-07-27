package com.github.computer114514.carriage.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

import java.util.Objects;

public enum FreightRuleTypeEnum implements BaseEnum {
    DISTRICT(1,"同县"),
    CITY(2,"同城"),
    PROVINCE(3,"省内"),
    INTER_PROVINCE(4,"跨省");

    @EnumValue
    private final int code;
    private final String desc;


    FreightRuleTypeEnum(int code, String desc){
        this.code=code;
        this.desc=desc;
    }

    @Override
    @JsonValue
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.desc;
    }

    @JsonCreator
    public static FreightRuleTypeEnum getByCode(Integer code){
        FreightRuleTypeEnum[] values = FreightRuleTypeEnum.values();
        for (FreightRuleTypeEnum value : values) {
            if(Objects.equals(value.getCode(), code)){
                return value;
            }
        }
        return null;
    }
}
