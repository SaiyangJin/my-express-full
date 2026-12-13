package com.github.computer114514.common.entity;

import lombok.Data;

//统一接口响应封装类
@Data
public class  ResponseEntity<V> {
    private int code;
    private String msg;
    private V data;

    private ResponseEntity(V data){
        this.data=data;
        this.code=200;
    }

    private ResponseEntity(String msg,int code){
        this.msg=msg;
        this.code=code;
    }
    private ResponseEntity(){
        this.code=200;
    }

    public static <M> ResponseEntity<M> success(M object){
        return new ResponseEntity<>(object);
    }
    public static  ResponseEntity<Void> success(){
        return new ResponseEntity<>();
    }

    public static <M> ResponseEntity<M> error(String msg){
        return new ResponseEntity<>(msg,500);
    }

    public static <M> ResponseEntity<M> error(String msg,int code){
        return new ResponseEntity<>(msg,code);
    }

}
