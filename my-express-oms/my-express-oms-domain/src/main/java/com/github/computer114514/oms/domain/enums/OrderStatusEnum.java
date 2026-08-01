package com.github.computer114514.oms.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.github.computer114514.common.enums.interfaces.BaseEnum;

public enum OrderStatusEnum implements BaseEnum {
    CREATED(1,"未取件"),
    PROCESSING(2,"已取件"),
    TRANSPORTING(3,"运输中"),
    COMPLETED(4,"已完成"),
    REJECTED(5,"拒收"),
    USER_CANCELED(6,"被用戶取消");

    @EnumValue
    private final int code;
    private final String desc;


    OrderStatusEnum(int code, String desc){
        this.code=code;
        this.desc=desc;
    }

    @Override
    public Integer getCode() {
        return this.code;
    }

    @Override
    public String getValue() {
        return this.desc;
    }
}
