package com.github.computer114514.driver.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

import java.util.Objects;

public enum DriverQueryTypeEnum implements BaseEnum {
    READY(1,"待出发"),
    TRANSPORTING(2,"运输中"),
    ARRIVED(3,"已到站");

    @EnumValue
    private final int code;
    private final String desc;


    DriverQueryTypeEnum(int code, String desc){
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
    public static DriverQueryTypeEnum getByCode(Integer code){
        DriverQueryTypeEnum[] values = DriverQueryTypeEnum.values();
        for (DriverQueryTypeEnum value : values) {
            if(Objects.equals(value.getCode(), code)){
                return value;
            }
        }
        return null;
    }
}
