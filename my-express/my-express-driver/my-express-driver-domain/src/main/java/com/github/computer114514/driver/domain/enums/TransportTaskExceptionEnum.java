package com.github.computer114514.driver.domain.enums;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum TransportTaskExceptionEnum implements BaseExceptionEnum {
    TYPE_ERROR(14001,"查询类型异常"), TASK_NOT_FOUND(14002, "任务不存在或已被删除"), UNAUTHORIZED(14003,"无权访问！" );
    private final int code;
    private final String msg;
    private final int status;

    TransportTaskExceptionEnum(int code, String msg){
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
