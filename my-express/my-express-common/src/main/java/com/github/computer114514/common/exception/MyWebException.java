package com.github.computer114514.common.exception;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;
import lombok.Getter;

@Getter
public class MyWebException extends RuntimeException{
    //异常代码
    private Integer code;
    //异常信息
    private String msg;

    private Integer status;

    public MyWebException(BaseExceptionEnum baseExceptionEnum){
        super(baseExceptionEnum.getValue());
        this.status= baseExceptionEnum.getStatus();
        this.msg=baseExceptionEnum.getValue();
        this.code=baseExceptionEnum.getCode();
    }
    public MyWebException(Integer code,String msg){
        super(msg);
        this.code=code;
        this.msg=msg;
    }

}
