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
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.LocalDateTime;

//全局异常处理器
@RestControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    /**
     *正常的业务异常，无需打日志，只需返回前端
     * 返回200
     */

    @ExceptionHandler(MyWebException.class)
    public ResponseEntity<Void> handleMyWebException(MyWebException e){
        return ResponseEntity.error(e.getMsg(),e.getCode());
    }

    /**
     * 系统级拦截的异常，返回500
     */
    @ExceptionHandler(MyException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Void> handleMyException(MyException myException){
        log.error("[{}]捕获到预知的系统异常:错误代码:{},错误信息:{}，堆栈信息：", LocalDateTime.now(),myException.getCode(),myException.getMsg(),myException.getException());
        return ResponseEntity.error("系统错误~",500);
    }

    /**
     * 前端参数校验的异常，返回200
     * @param e
     * @return
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Void> handleMethodArgumentNotValidException(MethodArgumentNotValidException e){
//        log.warn("业务异常，参数错误，堆栈信息：",e);
        return ResponseEntity.error("参数错误:"+ (ObjectUtil.isNotEmpty(e.getFieldError())?e.getFieldError().getDefaultMessage():"参数错误"),400);
    }

    /**
     * Jwt过期的异常，返回200
     * @param e
     * @return
     */
    @ExceptionHandler(ExpiredJwtException.class)
    public ResponseEntity<Void> handleExpiredJwtException(ExpiredJwtException e){
        return ResponseEntity.error("登录超时~请重新登录",401);
    }

    /**
     * 兜底的异常处理，返回500
     * @param e
     * @return
     */
    @ExceptionHandler(RuntimeException.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Void> handleRuntimeException(RuntimeException e){
        log.error("[{}]未知系统错误！错误信息:{}",LocalDateTime.now(),e.getMessage(),e);
        return ResponseEntity.error("系统错误~",500);
    }


    /**
     * Feign转发问题兜底拦截器，返回500
     * @param e
     * @return
     */
    @ExceptionHandler({FeignException.class, DecodeException.class})
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public ResponseEntity<Void> handleDecodeException(Exception e){
        Throwable cause = e.getCause();
        if(cause instanceof MyWebException myWebException){
            log.error("[{}]业务异常：{}",LocalDateTime.now(), myWebException.getMsg(),e);
            return ResponseEntity.error(myWebException.getMsg(),myWebException.getCode());
        }
        if(cause instanceof MyException myException){
            log.error("[{}]系统异常：{}",LocalDateTime.now(), myException.getMsg(),e);
            return ResponseEntity.error(myException.getMsg(),myException.getCode());
        }
        log.error("[{}]系统异常：Feign转化异常{}",LocalDateTime.now(), e.getMessage(),e);
        return ResponseEntity.error("系统错误~",500);
    }

//    @ExceptionHandler(ConverterException.class)
//    public ResponseEntity<Void> handleConverterException(ConverterException e){
//        log.warn("系统错误！",e);
//        return ResponseEntity.error("系统错误~",500);
//    }

}
