package com.github.computer114514.transport.domain.enums;

import com.baomidou.mybatisplus.annotation.EnumValue;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;

@Getter
public enum WaybillStatusEnum {
    CREATED(1, "新建"),
    ARRIVED_NODE(2, "到达节点"),
    IN_TRANSIT(3, "运输中"),
    ARRIVED_END(4, "到达终点");

    @EnumValue // 标记该字段为数据库存储值
    @JsonValue // 标记该字段为 JSON 序列化值
    private final int code;
    private final String desc;

    WaybillStatusEnum(int code, String desc) {
        this.code = code;
        this.desc = desc;
    }
}