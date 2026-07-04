package com.github.computer114514.enums.manager.courier;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.enums.BaseEnum;
import com.github.computer114514.enums.courierEnd.CourierTaskQueryTypeEnum;

public enum CourierOnDutyEnum implements BaseEnum {
    HOILDAY(0,"休息"),
    ON_DUTY(1,"在岗");

    @EnumValue
    private final int code;
    private final String desc;

    CourierOnDutyEnum(int code, String desc){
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
