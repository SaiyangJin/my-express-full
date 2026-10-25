package com.github.computer114514.common.config.cache;

import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;

import java.util.Collection;
//@Component、


/**
 * 自定义缓存管理器，用于获取缓存实例
 */
public class MultilevelCacheManager implements CacheManager {
    private final CaffeineCacheManager caffeineCacheManager;
    private final RedisCacheManager redisCacheManager;


    /**
     * 构造函数，传入两个缓存管理器，一个用于内存缓存，一个用于redis缓存
     */
    public MultilevelCacheManager(CaffeineCacheManager caffeine,RedisCacheManager redis) {
        caffeineCacheManager=caffeine;
        redisCacheManager=redis;
    }

    /**
     * 获取缓存实例，也就是springCache需要的干活的缓存类
     */
    @Override
    public Cache getCache(@NonNull String name) {
        return new MyCache(caffeineCacheManager.getCache(name),redisCacheManager.getCache(name));
    }
    /**
     * 获取缓存用的元元素
     */
    @Override
    public Collection<String> getCacheNames() {
        return caffeineCacheManager.getCacheNames();
    }
}
