package com.github.computer114514.courier.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.enums.BaseEnum;
import com.github.computer114514.common.enums.BaseExceptionEnum;

public enum CourierTaskExceptionEnum implements BaseExceptionEnum {
    TASK_BELONG_ERROR(5001,"无权限处理当前任务"),
    TASK_NOT_FOUND(5002,"订单不存在"),
    TASK_COMPLETED(5003,"订单已完成");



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
