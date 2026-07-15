package com.github.computer114514.common.handler;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

//全局异常处理器
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    //web异常，返回前端异常信息
    @ExceptionHandler(MyWebException.class)
    public ResponseEntity<Void> handleMyWebException(MyWebException e){
        log.warn("业务异常：{}", e.getMsg());
        return ResponseEntity.error(e.getMsg(),e.getCode());
    }

    @ExceptionHandler(MyException.class)
    public ResponseEntity<Void> handleMyException(MyException e){
        log.warn("业务异常：{}", e.getMsg());
        return ResponseEntity.error(e.getMsg(),e.getCode());
    }



    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e){
        log.warn("业务异常",e);
        return ResponseEntity.error("参数错误:"+ (ObjectUtil.isNotEmpty(e.getFieldError())?e.getFieldError().getDefaultMessage():"参数错误"),400);
    }
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Void> handleRuntimeException(RuntimeException e){
        log.warn("系统错误！",e);
        return ResponseEntity.error("系统错误~",500);
    }
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Void> handleExpiredJwtException(ExpiredJwtException e){
        return ResponseEntity.error("登录超时~请重新登录",401);
    }
}
