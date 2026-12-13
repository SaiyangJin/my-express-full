package com.github.computer114514.common.rabbit;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.computer114514.common.config.cache.CacheConfig;
import com.github.computer114514.common.constant.RabbitMqConstant;
import com.github.computer114514.common.exception.MyException;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.stereotype.Component;

/**
 * 这个类是清除缓存的工具类，接收广播信息并清除本机缓存
 * 专门用于SpringCache！
 */


@Component
// 仅当同时存在 RabbitMQ 与 Redis 与 Caffeine 时才注册：

@RequiredArgsConstructor
@ConditionalOnClass(name = {
        "org.springframework.data.redis.connection.RedisConnectionFactory",
        "org.springframework.cache.caffeine.CaffeineCacheManager",
        "org.springframework.amqp.rabbit.annotation.RabbitListener"
})
public class CacheListener {
    private final  CacheManager cacheManager;

    /**
     * 这个方法是清除本机器Spring Cache缓存用的
     * @param cacheRemoveMsgDTO
     */
    @RabbitListener(bindings = @QueueBinding(value = @Queue,
    exchange = @Exchange(value = RabbitMqConstant.CACHE_REMOVE_FANOUT,type = ExchangeTypes.FANOUT)))
//    方法按需注入

    public void clearCaffeineCache(CacheRemoveMsgDTO cacheRemoveMsgDTO){
        String key = cacheRemoveMsgDTO.getKey();
        try{
            //根据cacheNames获取缓存。
            Cache cache = cacheManager.getCache(cacheRemoveMsgDTO.getCacheNames());
            if(ObjectUtil.isEmpty(cache)){
                return;
            }
            boolean isNumber = StrUtil.isNumeric(key);
            if(isNumber){
                cache.evict(Convert.toLong(key));
            }else{
                cache.evict(Convert.toStr(key));
            }
            //这边就传Cacheable注解的key就行了。
        }catch(Exception e){
            throw new MyException("缓存清空错误,"+e.getMessage());
        }
    }
}
