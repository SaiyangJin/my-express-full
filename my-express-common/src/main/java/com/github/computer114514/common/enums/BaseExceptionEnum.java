package com.github.computer114514.common.enums;

import com.fasterxml.jackson.databind.ser.Serializers;

public interface BaseExceptionEnum extends BaseEnum {
    Integer getStatus();
}
