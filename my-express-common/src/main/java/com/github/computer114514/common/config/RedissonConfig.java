package com.github.computer114514.common.config;

import org.redisson.Redisson;
import org.redisson.api.RedissonClient;
import org.redisson.client.codec.StringCodec;
import org.redisson.config.Config;
import org.redisson.config.SingleServerConfig;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.boot.autoconfigure.data.redis.RedisProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
@ConditionalOnClass(RedissonClient.class)
public class RedissonConfig {
    //Redisson客户端的配置：文本编码、单服务连接信息、连接池大小，最小空闲连接数，
    @Bean(destroyMethod = "shutdown")
    //spring容器关闭的时候，会执行shutdown方法，优雅的关闭。
    public  RedissonClient redissonClient(RedisProperties redisProperties){
        Config config = new Config();
        //设置编码方式
        config.setCodec(new StringCodec());
        //定义单服务器配置
        SingleServerConfig server = config.useSingleServer()
                //设置地址
                .setAddress("redis://" + redisProperties.getHost() + ":" + redisProperties.getPort())
                //设置数据库
                .setDatabase(redisProperties.getDatabase())
                // 默认连接池是 64，16G 的机器没必要
                .setConnectionPoolSize(8)
                .setConnectionMinimumIdleSize(2);
        //如果有密码设置密码
        if (StringUtils.hasText(redisProperties.getPassword())) {
            server.setPassword(redisProperties.getPassword());
        }
        return Redisson.create(config);
    }
}
