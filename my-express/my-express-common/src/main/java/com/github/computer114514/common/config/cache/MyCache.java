package com.github.computer114514.common.config.cache;

import com.github.computer114514.common.utils.RedisFusingCounter;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.cache.Cache;

import java.util.concurrent.Callable;
@Slf4j
@RequiredArgsConstructor
/*
  干活的缓存类
 */
public class MyCache implements Cache {
    private final Cache caffeineCache;
    private final Cache redisCache;
    private final  RedisFusingCounter redisFusingCounter;

    /**
     * 获取缓存方法
     * @param key the key whose associated value is to be returned
     */
    @Override
    public ValueWrapper get(@NonNull Object key) {
        //先从caffeine找找有没有对应缓存
        ValueWrapper valueWrapper = caffeineCache.get(key);
        if(valueWrapper!=null){
            return valueWrapper;
        }
        //然后试着依赖Redis，不能就熔断
        if(redisFusingCounter.tryAcquire()){
            try {
                ValueWrapper valueWrapper1 = redisCache.get(key);
                redisFusingCounter.recordSuccess();
                if(valueWrapper1!=null){
                    //redis获取成功了
                    caffeineCache.put(key,valueWrapper1.get());
                    return valueWrapper1;
                }
            } catch (Exception e) {
                //这边就是redis的操作，所以不用判断是不是redis的异常，不同于AOP
                log.error("Redis获取缓存出现异常！",e);
                redisFusingCounter.recordFailure();
            }
        }
        //redis熔断了，走兜底吧，这时候直接return null即可
        return null;
    }

    @Override
    public void put(@NonNull Object key, Object value) {
        caffeineCache.put(key,value);
        if(redisFusingCounter.tryAcquire()){
            try {
                redisCache.put(key,value);
                redisFusingCounter.recordSuccess();
            } catch (Exception e) {
                log.error("Redis存入缓存出现异常！",e);
                redisFusingCounter.recordFailure();
            }
        }
    }

    @Override
    public void evict(@NonNull Object key) {
        caffeineCache.evict(key);
        if(redisFusingCounter.tryAcquire()){
            try {
                redisCache.evict(key);
                redisFusingCounter.recordSuccess();
            } catch (Exception e) {
                log.error("Redis删除缓存出现异常！",e);
                redisFusingCounter.recordFailure();
            }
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
        if(redisFusingCounter.tryAcquire()){
            try {
                T redis = redisCache.get(key, type);
                redisFusingCounter.recordSuccess();
                if(redis!=null){
                    caffeineCache.put(key,redis);
                    return redis;
                }
            } catch (Exception e) {
                log.error("Redis获取缓存出现异常！",e);
                redisFusingCounter.recordFailure();
            }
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

        if(redisFusingCounter.tryAcquire()) {
            try {
                ValueWrapper l2Wrapper = redisCache.get(key);
                redisFusingCounter.recordSuccess();
                if (l2Wrapper != null) {
                    T redisValue = (T) l2Wrapper.get();
                    caffeineCache.put(key, redisValue); // 回填 L1
                    return redisValue;
                }
            } catch (Exception e) {
                log.error("Redis获取缓存出现异常！", e);
                redisFusingCounter.recordFailure();
            }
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
        if(redisFusingCounter.tryAcquire()){
            try {
                redisCache.clear();
                redisFusingCounter.recordSuccess();
            } catch (Exception e) {
                log.error("Redis清空缓存出现异常！",e);
                redisFusingCounter.recordFailure();
            }
        }
    }
}
