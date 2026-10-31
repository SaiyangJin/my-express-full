package com.github.computer114514.common.enums;

import com.github.computer114514.common.enums.interfaces.BaseEnum;
import lombok.Getter;

public enum RedisFusingCounterStatusEnum implements BaseEnum {
    OPEN(1,"OPEN"),//熔断开启，无法正常逻辑
    CLOSE(2,"CLOSE"),//熔断关闭，正常继续
    HALF_OPEN(3,"HALF_OPEN");//窗口期，成功可以关闭熔断

    @Getter
    private Integer code;
    private String message;

    @Override
    public String getValue() {
        return this.message;
    }

    RedisFusingCounterStatusEnum(int code, String message) {
        this.code = code;
        this.message = message;
    }
}
