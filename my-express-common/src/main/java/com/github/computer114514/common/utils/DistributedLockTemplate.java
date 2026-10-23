package com.github.computer114514.common.utils;


import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.exception.MyException;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.LinkedList;
import java.util.List;
import java.util.UUID;
@Slf4j
public class DistributedLockTemplate {
    //判断并删除的lua脚本
    private final static String DELETE_LUA= """
            if redis.call('get',KEYS[1]) ==ARGV[1] then
                return redis.call('del',KEYS[1])
            else
                return 0
            end
            """;
    public static final DefaultRedisScript<Long> LUA_DELETE_SCRIPT = new DefaultRedisScript<>(DELETE_LUA, Long.class);

    @Resource
    private StringRedisTemplate stringRedisTemplate;




    public static void main(String[] args) {
        DistributedLockTemplate distributedLockTemplate = new DistributedLockTemplate();
        distributedLockTemplate.extracted("tes");
    }

    private void extracted(String key) {
        //取锁，取锁成功才能执行，不然continue
        String lockKey="lock:"+key;
        //生成密钥，防止误操作其他线程的锁
        String lockValue= UUID.randomUUID().toString();
        //加锁
        Boolean isGetLock = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, Duration.of(180, ChronoUnit.SECONDS));
        //只有isGetLock内容正确的等于了True，才能继续逻辑,取锁失败可能是false或者null，null是pipeline和事务的情况下可能会发生的

        if(!Boolean.TRUE.equals(isGetLock)){
            log.warn("本路线正在被处理，跳过");
        }
        //成功获取到了锁！开始执行逻辑
        try {
            /**
             * 业务逻辑
             */
        }finally {
            //成不成功都会删除锁
            try {
                //执行lua脚本
                stringRedisTemplate.execute(LUA_DELETE_SCRIPT
                        ,List.of(lockKey)
                        ,lockValue);
            } catch (Exception e) {
                //防止执行lua抛异常吞掉原始异常
                log.error("执行删除锁[{}]脚本时出现错误,错误信息:",lockKey,e);
            }
        }
    }

}
