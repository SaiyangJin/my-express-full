package com.github.computer114514.transport.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum WaybillExceptionEnum implements BaseExceptionEnum {
    //顺延就是4吧，机构错误码
    ORGAN_NOT_FOUND(15001, "机构不存在!"),
    PARAMS_ERROR(15002, "参数不能为空!"),
    WAYBILL_NOT_FOUND(15003, "运单不存在!"), WAYBILL_STATUS_ERROR(15004, "运单状态错误!");
    private final int code;
    private final String msg;
    private final int status;

    WaybillExceptionEnum(int code, String msg){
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
