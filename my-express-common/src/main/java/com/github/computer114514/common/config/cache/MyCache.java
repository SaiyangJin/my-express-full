package com.github.computer114514.common.config.cache;

import org.springframework.cache.Cache;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.stereotype.Component;

import java.util.concurrent.Callable;

public class MyCache implements Cache {
    private Cache caffeineCache;
    private Cache redisCache;
    public MyCache(Cache caffeine, Cache redis) {
        caffeineCache=caffeine;
        redisCache=redis;
    }

    @Override
    public ValueWrapper get(Object key) {
        ValueWrapper valueWrapper = caffeineCache.get(key);
        if(valueWrapper!=null){
            return valueWrapper;
        }
        ValueWrapper valueWrapper1 = redisCache.get(key);
        if(valueWrapper1!=null){
            caffeineCache.put(key,valueWrapper1.get());
            return valueWrapper1;
        }
        return null;
    }

    @Override
    public void put(Object key, Object value) {
        caffeineCache.put(key,value);
        redisCache.put(key,value);
    }

    @Override
    public void evict(Object key) {
        caffeineCache.evict(key);
        redisCache.evict(key);
    }

    @Override
    public String getName() {
        return redisCache.getName();
    }

    @Override
    public Object getNativeCache() {
        return this;
    }

    @Override
    public <T> T get(Object key, Class<T> type) {

        T caffeine = caffeineCache.get(key, type);
        if(caffeine!=null){
            return caffeine;
        }
        T redis = redisCache.get(key, type);
        if(redis!=null){
            caffeineCache.put(key,redis);
            return redis;
        }
        return null;
    }

    @Override
    public <T> T get(Object key, Callable<T> valueLoader) {
        // 1. 先查 L1 (纯查询，不带 loader)
        ValueWrapper l1Wrapper = caffeineCache.get(key);
        if (l1Wrapper != null) {
            return (T) l1Wrapper.get();
        }

        // 2. L1 miss，查 L2 (纯查询，不带 loader)
        ValueWrapper l2Wrapper = redisCache.get(key);
        if (l2Wrapper != null) {
            T redisValue = (T) l2Wrapper.get();
            caffeineCache.put(key, redisValue); // 回填 L1
            return redisValue;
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
        redisCache.clear();
    }
}
