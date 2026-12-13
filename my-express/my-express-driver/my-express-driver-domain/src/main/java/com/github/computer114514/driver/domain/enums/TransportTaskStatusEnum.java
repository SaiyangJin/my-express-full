package com.github.computer114514.driver.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

import java.util.Objects;

public enum TransportTaskStatusEnum implements BaseEnum {
    CREATED(1,"待出发"),
    PROCESSING(2,"运输中"),
    ARRIVED(3,"已到站"),
    COMPLETED(4,"已完成");

    @EnumValue
    private final int code;
    private final String desc;


    TransportTaskStatusEnum(int code, String desc){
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
    public static TransportTaskStatusEnum getByCode(Integer code){
        TransportTaskStatusEnum[] values = TransportTaskStatusEnum.values();
        for (TransportTaskStatusEnum value : values) {
            if(Objects.equals(value.getCode(), code)){
                return value;
            }
        }
        return null;
    }
}
