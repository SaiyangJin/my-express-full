package com.github.computer114514.common.handler;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.exception.ConverterException;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import feign.FeignException;
import feign.codec.DecodeException;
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
    //正常的业务异常，无需打日志，只需返回前端
    @ExceptionHandler(MyWebException.class)
    public ResponseEntity<Void> handleMyWebException(MyWebException e){
        return ResponseEntity.error(e.getMsg(),e.getCode());
    }

    /**
     * 系统级拦截的异常
     */
    @ExceptionHandler(MyException.class)
    public ResponseEntity<Void> handleMyException(MyException myException){
        log.error("捕获到预知的系统异常:错误代码:{},错误信息:{}，堆栈信息：", myException.getCode(),myException.getMsg(),myException.getException());
        return ResponseEntity.error("系统错误~",500);
    }

    /**
     * 前端参数校验的异常
     * @param e
     * @return
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e){
//        log.warn("业务异常，参数错误，堆栈信息：",e);
        return ResponseEntity.error("参数错误:"+ (ObjectUtil.isNotEmpty(e.getFieldError())?e.getFieldError().getDefaultMessage():"参数错误"),400);
    }

    /**
     * Jwt过期的异常
     * @param e
     * @return
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Void> handleExpiredJwtException(ExpiredJwtException e){
        return ResponseEntity.error("登录超时~请重新登录",401);
    }

    /**
     * 兜底的异常处理
     * @param e
     * @return
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Void> handleRuntimeException(RuntimeException e){
        log.error("【严重】未知系统错误！错误信息:{}",e.getMessage(),e);
        return ResponseEntity.error("系统错误~",500);
    }


    /**
     * Feign转发问题兜底拦截器
     * @param e
     * @return
     */
    @ExceptionHandler({FeignException.class, DecodeException.class})
    public ResponseEntity<Void> handleDecodeException(Exception e){
        Throwable cause = e.getCause();
        if(cause instanceof MyWebException myWebException){
            log.error("业务异常：{}", myWebException.getMsg(),e);
            return ResponseEntity.error(myWebException.getMsg(),myWebException.getCode());
        }
        if(cause instanceof MyException myException){
            log.error("系统异常：{}", myException.getMsg(),e);
            return ResponseEntity.error(myException.getMsg(),myException.getCode());
        }
        log.error("系统异常：Feign转化异常{}", e.getMessage(),e);
        return ResponseEntity.error("系统错误~",500);
    }

//    @ExceptionHandler(ConverterException.class)
//    public ResponseEntity<Void> handleConverterException(ConverterException e){
//        log.warn("系统错误！",e);
//        return ResponseEntity.error("系统错误~",500);
//    }

}
