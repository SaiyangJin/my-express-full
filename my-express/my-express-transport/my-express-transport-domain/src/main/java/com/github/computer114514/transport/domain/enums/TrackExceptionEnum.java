package com.github.computer114514.transport.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum TrackExceptionEnum implements BaseExceptionEnum {
    //顺延就是4吧，机构错误码
    ORGAN_ERROR(9001, "起终点机构错误,请检查");
    private final int code;
    private final String msg;
    private final int status;

    TrackExceptionEnum(int code, String msg){
        this.code=code;
        this.msg=msg;
        this.status=500;
        //一直是500，有需要再
    }


    @Override
    public Integer getStatus() {
        return 0;
    }

    @Override
    public Integer getCode() {
        return 0;
    }

    @Override
    public String getValue() {
        return "";
    }
}
