package com.github.computer114514.common.config.cache;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.cache.expiry.Duration;
import java.util.concurrent.TimeUnit;
@Configuration
public class CaffeineConfig {
    /**
     * 自定义的Caffeine缓存，不用springcache的，哪个是自动的，功能少的
     * @return
     */
    @Bean
    public Cache<String, Object> cache(){
        return Caffeine.newBuilder().maximumSize(1000).expireAfterWrite(30, TimeUnit.SECONDS).build();
    }
}
