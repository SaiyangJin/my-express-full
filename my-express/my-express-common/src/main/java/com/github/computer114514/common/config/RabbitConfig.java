package com.github.computer114514.common.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;


@Configuration
// 仅当类路径存在 RabbitMQ 时才装配，避免未引入 amqp 的服务因缺 ConnectionFactory 启动失败
@ConditionalOnClass(ConnectionFactory.class)
public class RabbitConfig {
    //负责把消息 json 和 Bean(如DTO) 转换的转化器
    @Bean
    public MessageConverter Jackson2MessageConverter(){
        return new Jackson2JsonMessageConverter();
    }

    /**
     *
     */

}
