package com.github.computer114514.oms.service.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.github.computer114514.common.constant.RabbitMqConstant.*;

@Configuration
public class OrderRabbitMqConfig {

    /**
     * 订单交换机
     */
    @Bean
    public DirectExchange orderExchange() {
        return ExchangeBuilder.directExchange(ORDER_DIRECT).durable(true).build();
    }

    /**
     * 订单取件状态更新队列
     */
    @Bean
    public Queue orderPickUpUpdateQueue() {
        return QueueBuilder.durable(ORDER_PICK_UP_UPDATE_QUEUE).build();
    }

    /**
     * 订单取件状态更新绑定
     */
    @Bean
    public Binding orderPickUpUpdateBinding() {
        return BindingBuilder.bind(orderPickUpUpdateQueue())
                .to(orderExchange())
                .with(ORDER_PICK_UP_UPDATE_ROUTE_KEY);
    }
}
