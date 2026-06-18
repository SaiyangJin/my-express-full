package com.github.computer114514.enums;

import lombok.Data;
import lombok.Getter;

@Getter
public enum ExceptionEnum {
    ACCOUNT_PASSWORD_ERROR(1001,"账号或密码错误！"),
    USER_PARAM_EMPTY(1002,"参数不能为空！"),
    PHONE_ERROR(1003,"请填写正确的手机号");
    private final int code;
    private final String msg;


    ExceptionEnum(int code,String msg){
        this.code=code;
        this.msg=msg;
    }
}
