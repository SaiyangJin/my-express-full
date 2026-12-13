package com.github.computer114514.common.annoations;


import net.bytebuddy.implementation.bind.annotation.RuntimeType;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.METHOD)//只能用于方法上
@Retention(RetentionPolicy.RUNTIME)//方便被aop拦截到
public @interface RedisFusing {
    //传入方法名，运行的时候动态查找
    String fallback() default "";
}
