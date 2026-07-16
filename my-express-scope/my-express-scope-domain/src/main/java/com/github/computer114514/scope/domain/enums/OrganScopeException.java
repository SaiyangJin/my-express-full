package com.github.computer114514.scope.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum OrganScopeException implements BaseExceptionEnum {
    ORGAN_NOT_FOUND(6001,"机构不存在!"),
    SENDER_NOT_SERVICE(6002,"您的位置不在服务范围,抱歉!"),
    RECEIVER_NOT_SERVICE(6003,"收件地点不在服务范围,抱歉!");


    private final int code;
    private final String msg;
    private final int status;


    OrganScopeException(int code, String msg){
        this.code=code;
        this.msg=msg;
        this.status=500;
        //一直是500，有需要再
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.msg;
    }


    @Override
    public Integer getStatus() {
        return this.status;
    }
}
