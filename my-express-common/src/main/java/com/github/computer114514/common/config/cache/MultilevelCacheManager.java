package com.github.computer114514.common.config.cache;

import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.stereotype.Component;

import java.util.Collection;
//@Component
public class MultilevelCacheManager implements CacheManager {
    private CaffeineCacheManager caffeineCacheManager;
    private RedisCacheManager redisCacheManager;
    public MultilevelCacheManager(CaffeineCacheManager caffeine,RedisCacheManager redis) {
        caffeineCacheManager=caffeine;
        redisCacheManager=redis;
    }

    @Override
    public Cache getCache(String name) {
        return new MyCache(caffeineCacheManager.getCache(name),redisCacheManager.getCache(name));
    }

    @Override
    public Collection<String> getCacheNames() {
        return caffeineCacheManager.getCacheNames();
    }
}
