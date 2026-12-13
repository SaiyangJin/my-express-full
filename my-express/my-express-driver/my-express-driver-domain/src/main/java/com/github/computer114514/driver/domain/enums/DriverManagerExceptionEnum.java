package com.github.computer114514.driver.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum DriverManagerExceptionEnum implements BaseExceptionEnum {
    //顺延就是3吧，运递员错误码
    DRIVER_NOT_FOUND(10001,"司机不存在"),
    CODE_ERROR(10002,"验证码错误");
    private final int code;
    private final String msg;
    private final int status;

    DriverManagerExceptionEnum(int code, String msg){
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
