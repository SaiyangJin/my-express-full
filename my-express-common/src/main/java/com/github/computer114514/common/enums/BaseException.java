package com.github.computer114514.common.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;

import java.util.Objects;

public enum BaseException implements BaseExceptionEnum {
    TOKEN_VALID_FAILED(401,"登录过期,请重新登录");

    private final int code;
    private final String desc;

    BaseException(int code, String desc){
        this.code=code;
        this.desc=desc;
    }

    public Integer getCode() {
        return this.code;
    }

    public String getValue() {
        return this.desc;
    }
    @JsonCreator
    public static BaseException getByCode(Integer code){
        BaseException[] values = BaseException.values();
        for (BaseException value : values) {
            if(Objects.equals(value.getCode(), code)){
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
