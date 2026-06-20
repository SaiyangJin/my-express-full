package com.github.computer114514.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.BaseEnum;
import lombok.Getter;

@Getter
public enum CourierTaskTypeEnum implements BaseEnum {
    UNPICKED(0,"未取件"),
    PICKED(1,"已取件"),
    ALL(2,"全部");

    @EnumValue
    private final int code;
    private final String desc;

    CourierTaskTypeEnum(int code, String desc){
        this.code=code;
        this.desc=desc;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.desc;
    }


    public static CourierTaskTypeEnum getByCode(int code){
        CourierTaskTypeEnum[] values = CourierTaskTypeEnum.values();
        for (CourierTaskTypeEnum value : values) {
            if(value.getCode()==code){
                return value;
            }
        }
        return null;
    }
}
