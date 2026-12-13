package com.github.computer114514.common.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum AuthExceptionEnum implements BaseExceptionEnum {
    ACCOUNT_PASSWORD_ERROR(1001,"账号或密码错误！"),
    USER_PARAM_EMPTY(1002,"参数不能为空！"),
    PHONE_ERROR(1003,"请填写正确的手机号"),
    LOGIN_EXPIRED(401,"登录过期,请重新登录");

    private final int code;
    private final String msg;
    private final int status;


    AuthExceptionEnum(int code, String msg){
        this.code=code;
        this.msg=msg;
        this.status=500;
        //一直是500，有需要再
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.msg;
    }


    @Override
    public Integer getStatus() {
        return this.status;
    }
}
