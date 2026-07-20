package com.github.computer114514.base.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

import java.util.Objects;

public enum TruckStatusEnum implements BaseEnum {
    RELAX(1,"待调度"),
    TRANSPORTING(2,"运输中");

    @EnumValue
    private final int code;
    private final String type;

    TruckStatusEnum(int code, String type){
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
    public static TruckStatusEnum getByCode(Integer code){
        TruckStatusEnum[] values = TruckStatusEnum.values();
        for (TruckStatusEnum value : values) {
            if(Objects.equals(value.getCode(), code)){
                return value;
            }
        }
        return null;
    }
}
