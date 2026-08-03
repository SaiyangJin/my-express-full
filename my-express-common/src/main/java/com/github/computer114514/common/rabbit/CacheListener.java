package com.github.computer114514.common.rabbit;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.config.cache.MultilevelCacheManager;
import com.github.computer114514.common.config.cache.MyCache;
import com.github.computer114514.common.constant.RabbitMqConstant;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import jakarta.annotation.Resource;
import org.springframework.amqp.core.ExchangeTypes;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.annotation.Queue;
import org.springframework.amqp.rabbit.annotation.QueueBinding;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

@Component
public class CacheListener {
    @Resource
    private CacheManager cacheManager;


    @RabbitListener(bindings = @QueueBinding(value = @Queue,
    exchange = @Exchange(value = RabbitMqConstant.CAFFEINE_REMOVE_FANOUT,type = ExchangeTypes.FANOUT)))
    public void clearCaffeineCache(CaffeineRemoveMsgDTO caffeineRemoveMsgDTO){
        try{
            //根据cacheNames获取缓存。
            Cache cache = cacheManager.getCache(caffeineRemoveMsgDTO.getCacheNames());
            System.out.println("到达了逻辑");
            if(ObjectUtil.isEmpty(cache)){
                return;
            }
            //这边就传Cacheable注解的key就行了。
            cache.evict(Convert.toLong(caffeineRemoveMsgDTO.getKey()));
        }catch(Exception e){
            throw new MyException("缓存清空错误,"+e.getMessage());
        }
    }
}
