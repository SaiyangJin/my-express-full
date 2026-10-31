package com.github.computer114514.configuration;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.security.Key;
import java.util.Objects;

@Configuration
@Slf4j
public class limitConfig {
    /**
     * 根据Ip限流的Keyresolver，你需要返回用户的ip作为一个限流的key，
     * 就是：归到哪个桶去计数，一个key一个桶
     */
    @Bean
    public KeyResolver ipKeyResolver(){
        //返回ip维度的判断逻辑
        return exchange -> {
            //获取到客户端ip
            String ip = exchange.getRequest().getHeaders().getFirst("X-Forwarded-For");
            //判断客户端ip有无，
            if(StrUtil.isBlank(ip)){
                //如果没有，说明用户处于本地测试，就兜底获取代理的ip作为限流ip
                //如果为null，直接抛异常
                 ip = Objects.requireNonNull(exchange.getRequest().getRemoteAddress()).getAddress().getHostAddress();
            }
            log.info("发送请求的ip是{}",ip);
            //如果有客户端ip，说明没有走代理，就直接拿来用，getRemoteAddress是代理的ip，除非是测试环境。不然绝对不能用代理ip！
            return Mono.just(ip);
        };
    }
}
