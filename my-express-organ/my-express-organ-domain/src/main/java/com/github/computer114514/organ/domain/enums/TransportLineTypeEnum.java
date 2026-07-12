package com.github.computer114514.organ.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.enums.BaseEnum;
import com.github.computer114514.common.enums.BaseExceptionEnum;

public enum TransportLineTypeEnum implements BaseEnum {
    CONNECTION(3,"接驳路线"),
    BRANCH(2,"支线"),
    MAIN(1,"干线");

    @EnumValue
    private final int code;
    private final String type;

    TransportLineTypeEnum(int code, String type){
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

    public static TransportLineTypeEnum getByCode(int code){
        TransportLineTypeEnum[] values = TransportLineTypeEnum.values();
        for (TransportLineTypeEnum value : values) {
            if(value.getCode()==code){
                return value;
            }
        }
        return null;
    }
}
