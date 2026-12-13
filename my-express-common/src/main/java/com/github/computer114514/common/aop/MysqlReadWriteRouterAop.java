package com.github.computer114514.common.aop;

import com.github.computer114514.common.annoations.ReadOnly;
import com.github.computer114514.common.utils.MysqlRouterThreadLocalUtil;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.junit.jupiter.api.Order;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;

/**
 * 读写分离确定数据源
 */
@Aspect
@Component
public class MysqlReadWriteRouterAop {
    @Around("@annotation(readOnly)")
    @Order(Ordered.HIGHEST_PRECEDENCE+1)//最高优先级，必须要获取到标记
    public Object around(ProceedingJoinPoint proceedingJoinPoint, ReadOnly readOnly) throws Throwable {
        //如果方法打上了这个注解，说明方法只读，需要打上标记
        //自定义一个threadlocal工具，向里面存储一个标记
        MysqlRouterThreadLocalUtil.saveRead();
        //继续方法
        try {
            return proceedingJoinPoint.proceed();
        } finally {
            //在每次请求结束的时候，清理本线程的 threadLocal 数据，防止线程池场景下的内存泄漏和脏数据问题
            MysqlRouterThreadLocalUtil.remove();
        }
    }
}
