package com.github.computer114514.common.config.cache;

import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.cache.Cache;

import java.util.concurrent.Callable;
@Slf4j
public class MyCache implements Cache {
    private final Cache caffeineCache;
    private final Cache redisCache;
    public MyCache(Cache caffeine, Cache redis) {
        caffeineCache=caffeine;
        redisCache=redis;
    }

    @Override
    public ValueWrapper get(@NonNull Object key) {
        ValueWrapper valueWrapper = caffeineCache.get(key);
        if(valueWrapper!=null){
            return valueWrapper;
        }
        try {
            ValueWrapper valueWrapper1 = redisCache.get(key);
            if(valueWrapper1!=null){
                caffeineCache.put(key,valueWrapper1.get());
                return valueWrapper1;
            }
        } catch (Exception e) {
            //如果redis宕机，也要继续流程，不能中断
            log.error("Redis获取缓存出现异常！",e);
        }
        return null;
    }

    @Override
    public void put(@NonNull Object key, Object value) {
        caffeineCache.put(key,value);
        try {
            redisCache.put(key,value);
        } catch (Exception e) {
            log.error("Redis设置缓存出现异常！",e);
        }
    }

    @Override
    public void evict(@NonNull Object key) {
        caffeineCache.evict(key);
        try {
            redisCache.evict(key);
        } catch (Exception e) {
            log.error("Redis删除缓存出现异常！",e);
        }
    }

    @Override
    public String getName() {
        return caffeineCache.getName();
    }

    @Override
    public Object getNativeCache() {
        return this;
    }

    @Override
    public <T> T get(@NonNull Object key, Class<T> type) {

        T caffeine = caffeineCache.get(key, type);
        if(caffeine!=null){
            return caffeine;
        }
        try {
            T redis = redisCache.get(key, type);
            if(redis!=null){
                caffeineCache.put(key,redis);
                return redis;
            }
        } catch (Exception e) {
            log.error("Redis获取缓存出现异常！",e);
        }
        return null;
    }

    @Override
    public <T> T get(@NonNull Object key, Callable<T> valueLoader) {
        // 1. 先查 L1 (纯查询，不带 loader)
        ValueWrapper l1Wrapper = caffeineCache.get(key);
        if (l1Wrapper != null) {
            return (T) l1Wrapper.get();
        }

        // 2. L1 miss，查 L2 (纯查询，不带 loader)
        try {
            ValueWrapper l2Wrapper = redisCache.get(key);
            if (l2Wrapper != null) {
                T redisValue = (T) l2Wrapper.get();
                caffeineCache.put(key, redisValue); // 回填 L1
                return redisValue;
            }
        } catch (Exception e) {
            log.error("Redis获取缓存出现异常！",e);
        }

        // 3. L1 & L2 都 miss，才由我们自己执行 valueLoader 查 DB
        T value;
        try {
            value = valueLoader.call();
        } catch (Exception e) {
            throw new ValueRetrievalException(key, valueLoader, e);
        }

        // 4. 查到 DB 数据后，双写回填 L1 和 L2
        if (value != null) {
            put(key, value); // 调用下面的 put 方法，同时写入 Caffeine 和 Redis
        }
        return value;
    }

    @Override
    public void clear() {
        caffeineCache.clear();
        try {
            redisCache.clear();
        } catch (Exception e) {
            log.error("Redis清空缓存出现异常！",e);
        }
    }
}
