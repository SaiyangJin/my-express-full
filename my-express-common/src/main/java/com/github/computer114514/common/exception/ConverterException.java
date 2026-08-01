package com.github.computer114514.common.exception;

import lombok.Getter;

@Getter
public class ConverterException extends RuntimeException {
    private Integer code;
    private String msg;

    public ConverterException(String message,Integer code) {
        msg=message;
        this.code=code;
    }
}
