package com.github.computer114514.admin.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum AdminExceptionEnum implements BaseExceptionEnum {
    //顺延就是3吧，运递员错误码
    PASSSWORD_ACCOUNT_ERROR(16001,"账号密码错误" );

    private final int code;
    private final String msg;
    private final int status;

    AdminExceptionEnum(int code, String msg){
        this.code=code;
        this.msg=msg;
        this.status=500;
        //一直是500，有需要再
    }

    @Override
    public Integer getStatus() {
        return this.status;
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
