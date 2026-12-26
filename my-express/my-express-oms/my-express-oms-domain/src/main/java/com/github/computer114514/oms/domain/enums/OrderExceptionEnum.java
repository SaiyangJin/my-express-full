package com.github.computer114514.oms.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum OrderExceptionEnum implements BaseExceptionEnum {
    SENDER_NOT_SERVICE(7001,"您的位置不在服务范围,抱歉!"),
    RECEIVER_NOT_SERVICE(7002,"收件地点不在服务范围,抱歉!"),
    ORDER_NOT_FOUND(7003,"订单不存在!" ),
    ORDER_CHECK_UNAUTHORIZED(7004, "你目前无权查看当前订单!"), ORDER_NOT_PICKED(7005,"订单未取件!" ), ORDER_STATUS_ERROR(7006,"订单状态错误!" );


    private final int code;
    private final String msg;
    private final int status;


    OrderExceptionEnum(int code, String msg){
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
