package com.github.computer114514.common.rabbit;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.computer114514.common.constant.RabbitMqConstant;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import static com.github.computer114514.common.constant.RabbitMqConstant.CUSTOMIZED_CACHE_REMOVE_FANOUT;

/**
 * 自定义缓存用的本地缓存请除类
 */
@ConditionalOnClass(name = {
        "org.springframework.data.redis.connection.RedisConnectionFactory",
        "com.github.benmanes.caffeine.cache.Cache",
        "org.springframework.amqp.rabbit.annotation.RabbitListener"
})
@AllArgsConstructor
@Slf4j
@Component
public class CustomizedCacheListener {
    public final StringRedisTemplate stringRedisTemplate;

    private final Cache<String, Object> cache;

    @RabbitListener(bindings = @QueueBinding(value = @Queue,
            exchange=@Exchange(value=CUSTOMIZED_CACHE_REMOVE_FANOUT,type = ExchangeTypes.FANOUT)))
    public void cacheRemove(CacheRemoveMsgSimpleDTO cacheRemoveMsgSimpleDTO) {
        log.warn("收到缓存删除消息，key={}", cacheRemoveMsgSimpleDTO.getCacheKey());
        //取出key
        String cacheKey = cacheRemoveMsgSimpleDTO.getCacheKey();
        //redis删除本key
        stringRedisTemplate.delete(cacheKey);
        //caffeine删除本key
        cache.invalidate(cacheKey);
    }
}
