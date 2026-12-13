package com.github.computer114514.organ.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

public enum OrganTypeEnum implements BaseEnum {
    AGENCY(3,"AGENCY"),
    TTC(2,"TTC"),
    OTC(1,"OTC");

    @EnumValue
    private final int code;
    private final String type;

    OrganTypeEnum(int code, String type){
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

    public static OrganTypeEnum getByCode(int code){
        OrganTypeEnum[] values = OrganTypeEnum.values();
        for (OrganTypeEnum value : values) {
            if(value.getCode()==code){
                return value;
            }
        }
        return null;
    }
}
