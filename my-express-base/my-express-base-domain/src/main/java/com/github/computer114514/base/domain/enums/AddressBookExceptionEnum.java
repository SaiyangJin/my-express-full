package com.github.computer114514.base.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum AddressBookExceptionEnum implements BaseExceptionEnum {
    //顺延就是3吧，运递员错误码
    USER_NOT_FOUND(12001,"用户不存在!"),
    IS_DEFAULT_ERROR(12002,"默认参数错误!"),
    ADDRESS_BOOK_NOT_FOUND(12003,"地址簿不存在" );

    private final int code;
    private final String msg;
    private final int status;

    AddressBookExceptionEnum(int code, String msg){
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
