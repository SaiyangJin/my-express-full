package com.github.computer114514.base.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

import java.util.Objects;

public enum TruckTypeEnum implements BaseEnum {
    MICRO(1,"微卡"),
    LIGHT(2,"轻卡"),
    MEDIUM(3,"中卡"),
    HEAVY(4,"重卡"),
    TRAILER(5,"半挂车");

    @EnumValue
    private final int code;
    private final String type;

    TruckTypeEnum(int code, String type){
        this.code=code;
        this.type=type;
    }

    @Override
    @JsonValue
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.type;
    }
    @JsonCreator
    public static TruckTypeEnum getByCode(Integer code){
        TruckTypeEnum[] values = TruckTypeEnum.values();
        for (TruckTypeEnum value : values) {
            if(Objects.equals(value.getCode(), code)){
                return value;
            }
        }
        return null;
    }
}
