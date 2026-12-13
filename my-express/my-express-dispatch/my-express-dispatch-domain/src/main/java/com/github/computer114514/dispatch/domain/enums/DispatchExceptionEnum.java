package com.github.computer114514.dispatch.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum DispatchExceptionEnum implements BaseExceptionEnum {
    //顺延就是3吧，运递员错误码
    ORGAN_NOT_FOUND(13001,"机构不存在或已被删除!"),
    PARAMS_ERROR(13002,"参数错误,检查是否为空" );
    private final int code;
    private final String msg;
    private final int status;

    DispatchExceptionEnum(int code, String msg){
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
