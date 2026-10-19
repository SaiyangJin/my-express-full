package com.github.computer114514.common.exception;

import com.github.computer114514.common.enums.interfaces.BaseExceptionEnum;
import lombok.Getter;

@Getter
public class MyException extends RuntimeException{
    //异常代码
    private Integer code;
    //异常信息
    private String msg;

    private Integer status;

    private Exception exception;

    public MyException() {

    }

    public MyException(BaseExceptionEnum baseExceptionEnum){
        this.status= baseExceptionEnum.getStatus();
        this.msg=baseExceptionEnum.getValue();
        this.code=baseExceptionEnum.getCode();
    }

    public MyException(String msg){
        super(msg);
        this.msg=msg;
    }

    public MyException(String str,Exception e){
        exception=e;
        msg=str;
        code=500;
    }




}
