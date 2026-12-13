package com.github.computer114514.courier.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

public enum CourierTaskStatusEnum implements BaseEnum {
    CREATED(0,"新建"),
    PROCESSING(1,"进行中"),
    COMPLETED(2,"已完成");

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
