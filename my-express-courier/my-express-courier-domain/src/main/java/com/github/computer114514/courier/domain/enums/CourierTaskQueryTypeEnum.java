package com.github.computer114514.courier.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;
import lombok.Getter;

@Getter
public enum CourierTaskQueryTypeEnum implements BaseEnum {
    UNPICKED(0,"未取件"),
    PICKED(1,"已取件"),
    ALL(2,"全部");

    @EnumValue
    private final int code;
    private final String desc;

    CourierTaskQueryTypeEnum(int code, String desc){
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
