package com.github.computer114514.courier.service.config;

import org.springframework.amqp.core.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import static com.github.computer114514.common.constant.RabbitMqConstant.*;

@Configuration
public class RabbitMqConfig {
    /**
     * 声明DLX，死信交换机
     */
    @Bean
    public DirectExchange exchangeDLX() {
        return ExchangeBuilder.directExchange(DLX_EXCHANGE)
                .durable(true) //broker重启，这个交换机还在
                .build();
    }

    /**
     * 声明本业务DLQ，死信队列，取名为courierDLQ
     */
    @Bean
    public Queue exchangeDLQ() {
        return QueueBuilder.durable(DLQ_COURIER_TASK) //非匿名队列，且持久化
                .build();
    }

    /**
     * 把业务DLQ和DLX绑定起来
     */
    @Bean
    public Binding courierBinding() {
        //这边spring对配置类做过优化，@Bean内部的自调用直接能获取对应的@Bean，而不是新创建一个对象
        return BindingBuilder.bind(exchangeDLQ()).to(exchangeDLX()).with(DLQ_COURIER_TASK);
    }

    /**
     * 声明业务的队列Bean
     * 把业务队列绑定到DLX
     */
    @Bean
    public Queue courierTaskCreateQueue(){
        return QueueBuilder.durable(COURIER_TASK_CREATE_QUEUE)
                .deadLetterExchange(DLX_EXCHANGE) //声明死信交换机的 api
                .deadLetterRoutingKey(DLQ_COURIER_TASK) //声明死信路由key
                .build();
    }

    /**
     * 声明快递员相关业务交换机
     */
    @Bean
    public DirectExchange courierExchange() {
        return ExchangeBuilder.directExchange(COURIER_TASK_DIRECT)
                .durable(true) //broker重启，这个交换机还在
                .build();
    }

    /**
     * 把业务队列绑定到业务交换机去
     */
    @Bean
    public Binding courierTaskCreateBinding(){
        return BindingBuilder.bind(courierTaskCreateQueue()).to(courierExchange()).with(COURIER_TASK_CREATE_ROUTE_KEY);
    }

    /**
     * 永久删除队列
     */
    @Bean
    public Queue courierTaskDeleteQueue(){
        return QueueBuilder.durable(COURIER_TASK_DELETE_QUEUE)
                .build();
    }

    /**
     * 转运信息创建队列
     */
    @Bean
    public Queue transportInfoCreateQueue() {
        return QueueBuilder.durable(TRANSPORT_INFO_CREATE_QUEUE).build();
    }

    /**
     * 转运交换机
     */
    @Bean
    public DirectExchange transportDirect() {
        return ExchangeBuilder.directExchange(TRANSPORT_DIRECT).durable(true).build();
    }

    /**
     * 转运信息创建绑定
     */
    @Bean
    public Binding transportInfoBinding() {
        return BindingBuilder.bind(transportInfoCreateQueue())
                .to(transportDirect())
                .with(TRANSPORT_INFO_CREATE_ROUTE_KEY);
    }

}
