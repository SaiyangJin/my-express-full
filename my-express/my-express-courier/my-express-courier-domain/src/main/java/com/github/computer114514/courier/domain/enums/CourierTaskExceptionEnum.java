package com.github.computer114514.courier.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

public enum CourierTaskExceptionEnum implements BaseExceptionEnum {
    TASK_BELONG_ERROR(5001,"无权限处理当前任务"),
    TASK_NOT_FOUND(5002,"任务不存在"),
    TASK_COMPLETED(5003,"任务已完成"),
    QUERY_PARAMS_ERROR(5004,"查询参数错误" );



    @EnumValue
    private final int code;
    private final String value;

    CourierTaskExceptionEnum(int code, String value){
        this.code=code;
        this.value=value;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.value;
    }


    public static CourierTaskQueryTypeEnum getByCode(int code){
        CourierTaskQueryTypeEnum[] values = CourierTaskQueryTypeEnum.values();
        for (CourierTaskQueryTypeEnum value : values) {
            if(value.getCode()==code){
                return value;
            }
        }
        return null;
    }

    @Override
    public Integer getStatus() {
        return 0;
    }
}
