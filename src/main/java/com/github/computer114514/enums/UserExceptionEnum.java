package com.github.computer114514.enums;

import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import org.springframework.stereotype.Service;

@Getter
public enum UserExceptionEnum {
    USER_NOT_FOUND(2001,"用户不存在");

    private final int code;
    private final String msg;


    UserExceptionEnum(int code,String msg){
        this.code=code;
        this.msg=msg;
    }
}
