package com.github.computer114514.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.BaseEnum;

public enum CourierTaskStatusEnum implements BaseEnum {
    CREATED(0,"新建"),
    PICKED_UP(1,"已取件");

    @EnumValue
    private final int code;
    private final String desc;

    CourierTaskStatusEnum(int code, String desc){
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




}
