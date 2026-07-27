package com.github.computer114514.courier.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

import java.util.Objects;

public enum CourierTaskTypeEnum implements BaseEnum {
    PICK_UP(1,"取件"),
    DISPATCH(2,"派件");

    @EnumValue
    private final int code;
    private final String type;

    CourierTaskTypeEnum(int code, String type){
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
    public static CourierTaskTypeEnum getByCode(Integer code){
        CourierTaskTypeEnum[] values = CourierTaskTypeEnum.values();
        for (CourierTaskTypeEnum value : values) {
            if(Objects.equals(value.getCode(), code)){
                return value;
            }
        }
        return null;
    }
}
