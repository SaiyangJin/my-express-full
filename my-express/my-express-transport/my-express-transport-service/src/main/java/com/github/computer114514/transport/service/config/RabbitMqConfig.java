package com.github.computer114514.transport.service.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.DirectExchange;
import org.springframework.amqp.core.ExchangeBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.QueueBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.github.computer114514.common.constant.RabbitMqConstant.DISPATCH_ARRIVE_FREIGHT_PLAN_QUEUE;
import static com.github.computer114514.common.constant.RabbitMqConstant.DISPATCH_ARRIVE_FREIGHT_PLAN_ROUTE_KEY;
import static com.github.computer114514.common.constant.RabbitMqConstant.DISPATCH_DIRECT;

/**
 * transport-service 自己声明所消费的到站流转队列/交换机/绑定
 */
@Configuration
public class RabbitMqConfig {

    /**
     * 运单到达流转业务队列
     */
    @Bean
    public Queue dispatchArriveFreightPlanQueue() {
        return QueueBuilder.durable(DISPATCH_ARRIVE_FREIGHT_PLAN_QUEUE).build();
    }

    /**
     * 调度交换机
     */
    @Bean
    public DirectExchange dispatchExchange() {
        return ExchangeBuilder.directExchange(DISPATCH_DIRECT).durable(true).build();
    }

    /**
     * 运单到达流转业务队列绑定
     */
    @Bean
    public Binding dispatchArriveFreightPlanBinding() {
        return BindingBuilder.bind(dispatchArriveFreightPlanQueue())
                .to(dispatchExchange())
                .with(DISPATCH_ARRIVE_FREIGHT_PLAN_ROUTE_KEY);
    }
}
