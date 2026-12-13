package com.github.computer114514.driver.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

import java.util.Objects;

public enum DriverStatusEnum implements BaseEnum {
    RELAX(1,"空闲"),
    PREPARING(2,"拉货中"),
    TRANSPORTING(3,"运输中");

    @EnumValue
    private final int code;
    private final String desc;


    DriverStatusEnum(int code, String desc){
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
    public static DriverStatusEnum getByCode(Integer code){
        DriverStatusEnum[] values = DriverStatusEnum.values();
        for (DriverStatusEnum value : values) {
            if(Objects.equals(value.getCode(), code)){
                return value;
            }
        }
        return null;
    }
}
