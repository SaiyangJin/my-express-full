package com.github.computer114514.base.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum TruckExceptionEnum implements BaseExceptionEnum {
    //顺延就是3吧，运递员错误码
    NUMBER_EXIST(11001,"操作失败：车牌号已存在"),
    CAR_NOT_FOUND(11002,"车辆不存在或已被删除"),
    COURIER_NOT_FOUND(11003,"快递员找不到"),
    ORGAN_ID_NOT_MATCH(11004, "组织Id不匹配");

    private final int code;
    private final String msg;
    private final int status;

    TruckExceptionEnum(int code, String msg){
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
