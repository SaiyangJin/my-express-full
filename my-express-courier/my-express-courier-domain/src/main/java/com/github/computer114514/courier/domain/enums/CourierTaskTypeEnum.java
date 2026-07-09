package com.github.computer114514.courier.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.enums.BaseEnum;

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
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.type;
    }


    public static CourierTaskQueryTypeEnum getByCode(int code){
        CourierTaskQueryTypeEnum[] values = CourierTaskQueryTypeEnum.values();
        for (CourierTaskQueryTypeEnum value : values) {
            if(value.getCode()==code){
                return value;
            }
        }
        return null;
    }
}
