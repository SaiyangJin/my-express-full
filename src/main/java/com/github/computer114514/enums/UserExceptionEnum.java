package com.github.computer114514.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.BaseEnum;

public enum UserExceptionEnum implements BaseEnum {
    USER_NOT_FOUND(2001,"用户不存在");

    @EnumValue
    private final int code;
    private final String msg;


    UserExceptionEnum(int code,String msg){
        this.code=code;
        this.msg=msg;
    }


    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.msg;
    }
}
