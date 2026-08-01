package com.github.computer114514.oms.domain.enums;

import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

public enum OrderQueryTypeEnum implements BaseEnum {
    UNSEND(1,"未寄出"),
    ALREADY_SEND(2,"已寄出"),
    CANCELED(3,"已取消");

    @EnumValue
    private final int code;
    private final String desc;

    OrderQueryTypeEnum(int code, String desc){
        this.code=code;
        this.desc=desc;
    }

    @Override
    @JsonValue
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.desc;
    }

    @JsonCreator
    public static OrderQueryTypeEnum fromCode(Integer code) {
        if (code == null) {
            return null;
        }
        for (OrderQueryTypeEnum e : values()) {
            if (ObjectUtil.equal(e.code,code)) {
                return e;
            }
        }
        throw new IllegalArgumentException("无效的订单状态码: " + code);
    }


}
