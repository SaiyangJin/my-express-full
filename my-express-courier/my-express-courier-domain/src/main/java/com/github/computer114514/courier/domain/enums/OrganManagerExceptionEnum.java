package com.github.computer114514.courier.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum OrganManagerExceptionEnum implements BaseExceptionEnum {
    //顺延就是4吧，机构错误码
    ORGAN_TYPE_ERROR(4001,"机构类型错误"),
    ORGAN_NAME_ERROR(4002,"机构名称格式错误"),
    OGRAN_ID_EMPTY(4003,"机构id不能为空"),
    ORGAN_NOT_FOUND(4004,"机构不存在");

    private final int code;
    private final String msg;
    private final int status;

    OrganManagerExceptionEnum(int code, String msg){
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
