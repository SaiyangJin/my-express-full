package com.github.computer114514.driver.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum DriverExceptionEnum implements BaseExceptionEnum {
    DRIVER_STATUS_ERROR(17001,"司机状态错误" );
    private final int code;
    private final String msg;
    private final int status;

    DriverExceptionEnum(int code, String msg){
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
