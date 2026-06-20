package com.github.computer114514.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.BaseEnum;

public enum LoginExceptionEnum implements BaseEnum {
    ACCOUNT_PASSWORD_ERROR(1001,"账号或密码错误！"),
    USER_PARAM_EMPTY(1002,"参数不能为空！"),
    PHONE_ERROR(1003,"请填写正确的手机号");

    @EnumValue
    private final int code;
    private final String msg;


    LoginExceptionEnum(int code, String msg){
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
