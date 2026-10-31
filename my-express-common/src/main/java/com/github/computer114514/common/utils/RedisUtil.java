package com.github.computer114514.common.utils;

import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;

@Slf4j
public class RedisUtil {
    /**
     * 判断异常类型可不简单，因为可能这个异常被包了好几层
     */
    public static boolean isRedisException(Throwable e) {
        //最深递归深度
        int maxDepth = 10;
        HashMap<Object, Object> objectObjectHashMap = new HashMap<>();
        int depth = 0;
        while(e!=null){
            //如果是redis异常，返回true(判断这个异常的类前缀是不是redis客户端)
            String name = e.getClass().getName();
            if(name.startsWith("io.lettuce.core")||
                    name.startsWith("org.redisson")||
                    name.startsWith("org.springframework.data.redis")
            ){
                return true;
            }
            e=e.getCause();
            depth++;
            if(depth>maxDepth){
                log.warn("Redis异常判断递归深度超过{}，可能有异常未被捕获", maxDepth);
                return false;
            }
        }
        return false;
    }
}
