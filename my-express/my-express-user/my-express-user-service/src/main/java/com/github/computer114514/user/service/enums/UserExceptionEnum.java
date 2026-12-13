package com.github.computer114514.user.service.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum UserExceptionEnum implements BaseExceptionEnum {
    //一个中转站
    USER_NOT_FOUND(2001,"用户不存在");

    private final int code;
    private final String msg;
    private final int status;


    UserExceptionEnum(int code,String msg){
        this.code=code;
        this.msg=msg;
        this.status=500;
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
