package com.github.computer114514.common.aop;

import cn.hutool.core.util.StrUtil;
import com.github.computer114514.common.annoations.RedisFusing;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.utils.RedisFusingCounter;
import com.github.computer114514.common.utils.RedisUtil;
import io.lettuce.core.RedisException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.data.redis.connection.RedisPipelineException;
import org.springframework.stereotype.Component;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * Redis 熔断的 AOP
 */
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class redisFusingAop {
    public final RedisFusingCounter redisFusingCounter;
    /**
     * 在执行@RedisFusing方法之前，需要判断refuse熔断计数器，如果到达极限就熔断，走兜底
     */
    @Around("@annotation(redisFusing)")//对加有RedisFusing注解的方法加上这个环绕对象，执行的时候会优先执行这个包装方法
    public Object around(ProceedingJoinPoint joinPoint, RedisFusing redisFusing) throws Throwable {
        //先查看redis服务能否被获取
        String fallback = redisFusing.fallback();

        if (redisFusingCounter.tryAcquire()) {
            log.info("edisFusingCounter.tryAcquire()允许请求redis");
            //说明Redis可以尝试访问
            try {
                Object proceed = joinPoint.proceed();
                redisFusingCounter.recordSuccess();
                return proceed;
            } catch (Throwable e) {
                //如果是业务异常，抛原异常
                if(!RedisUtil.isRedisException(e)){
                    throw e;
                }
                //记录失败
                redisFusingCounter.recordFailure();
                //redis执行失败，看看有没有兜底方法，如果没有就抛出异常
                if(StrUtil.isBlank(fallback)){
                    //如果为空，无兜底，抛出异常
                    throw e;
                }else {
                    //获取到原方法参数
                    return fallbackMethod(joinPoint, fallback);
                }
            }
        }else{
            log.info("{}的{} 方法执行时出错：当前redis已经熔断，熔断器信息：status: {}，count: {}，timeUntil: {}",joinPoint.getSignature().getDeclaringTypeName(), joinPoint.getSignature().getName(), redisFusingCounter.getRedisFusingCounterStatus(), redisFusingCounter.getCount(), redisFusingCounter.getTimeUntil());
            if(StrUtil.isBlank(fallback)){
                //如果为空，无兜底，抛出异常
                throw new MyException("【系统消息】Redis服务正处于熔断中");
            }else {
                //获取到原方法参数
                return fallbackMethod(joinPoint, fallback);
            }
        }
    }


    /**
     * redis走不了之后，执行的兜底方法
     * @param joinPoint
     * @param fallback
     * @return
     * @throws NoSuchMethodException
     * @throws IllegalAccessException
     * @throws InvocationTargetException
     */
    private static Object fallbackMethod(ProceedingJoinPoint joinPoint, String fallback) throws NoSuchMethodException, IllegalAccessException, InvocationTargetException {
        //redis不能访问，熔断了，那就走兜底
        //获取到原方法参数
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        //执行兜底方法：
        //先获取到兜底方法：在业务方法所在类中，通过名字和参数找到对应的方法
        Method method = joinPoint.getTarget().getClass().getMethod(fallback, signature.getParameterTypes());
        //然后执行兜底方法
        return method.invoke(joinPoint.getTarget(), joinPoint.getArgs());
    }
}
