package com.github.computer114514.organ.domain.enums;

import com.github.computer114514.common.enums.BaseExceptionEnum;

public enum TransportLineExceptionEnum implements BaseExceptionEnum {
    //顺延就是4吧，机构错误码
    ORGAN_NOT_FOUND(8001,"机构不存在,请检查机构填写"),
    LINE_TYPE_NOT_FOUND(8002, "路线类型不存在");
    private final int code;
    private final String msg;
    private final int status;

    TransportLineExceptionEnum(int code, String msg){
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
