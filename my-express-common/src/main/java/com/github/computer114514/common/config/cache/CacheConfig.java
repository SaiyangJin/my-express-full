package com.github.computer114514.common.config.cache;

import cn.hutool.core.util.RandomUtil;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.computer114514.common.utils.RedisFusingCounter;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.Jackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;

import java.time.Duration;
import java.util.concurrent.TimeUnit;

@Configuration
@EnableCaching
//启动spring-cache，因为缓存有性能开销

// 多级缓存以 Redis 为底层，仅当类路径存在 Redis 时才装配
@ConditionalOnClass(name = {
        "org.springframework.data.redis.connection.RedisConnectionFactory",
        "org.springframework.cache.caffeine.CaffeineCacheManager"
})
@RequiredArgsConstructor
public class CacheConfig {
    private final RedisFusingCounter redisFusingCounter;

    @Bean
    public RedisCacheManager redisCacheManager(RedisConnectionFactory redisConnectionFactory){
        ObjectMapper objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());
        objectMapper.activateDefaultTyping(    objectMapper.getPolymorphicTypeValidator(),
                ObjectMapper.DefaultTyping.NON_FINAL,
                JsonTypeInfo.As.PROPERTY);

        RedisCacheConfiguration configuration = RedisCacheConfiguration.defaultCacheConfig()
                //这里加个随机值，防止key同时过期,传入方法，这样每次使用才会重新计算
                .entryTtl((key,value)-> Duration.ofMinutes(3).plusSeconds(RandomUtil.randomInt(0,60)))
                .serializeKeysWith(RedisSerializationContext.SerializationPair.fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair.fromSerializer
                        (new GenericJackson2JsonRedisSerializer(objectMapper)))
                .disableCachingNullValues();

        return RedisCacheManager.builder(redisConnectionFactory)
                .cacheDefaults(configuration)
                .build();
    }

    /**
     * SpringCache需要一个缓存管理器来管理缓存，你在这个里面设置自定义缓存
     * 这边我自定义了一个缓存管理器，集成了Caffeine和Redis，书写如下Bean告知spring有这个一个自定义的CacheManager
     */
    @Bean
    @Primary
    //这个注解代表有多个bean的时候优先注入这个bean
    public CacheManager configCacheManager(RedisCacheManager redisCacheManager){
        CaffeineCacheManager caffeineCacheManager = new CaffeineCacheManager();
        caffeineCacheManager.setCaffeine(Caffeine.newBuilder()
                        .maximumSize(1000)
                        //不管怎么样，30s后数据必定过期：结合你的业务场景想一下，如果对旧数据的接受度不是特别高，那就设置这个
                        .expireAfterWrite(30,TimeUnit.SECONDS)
//                .expireAfterAccess(5, TimeUnit.MINUTES)//如果5分钟内有访问，那就更新过期时间，没有访问则丢弃缓存
        );
        return new MultilevelCacheManager(caffeineCacheManager, redisCacheManager,redisFusingCounter);
    }
}
