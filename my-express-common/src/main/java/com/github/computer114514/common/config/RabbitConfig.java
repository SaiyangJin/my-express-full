package com.github.computer114514.common.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.rabbit.annotation.Exchange;
import org.springframework.amqp.rabbit.config.SimpleRabbitListenerContainerFactory;
import org.springframework.amqp.rabbit.connection.ConnectionFactory;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.retry.support.RetryTemplate;

import static com.github.computer114514.common.constant.RabbitMqConstant.CAFFEINE_REMOVE_FANOUT;

@Configuration
public class RabbitConfig {
    @Bean
    public MessageConverter Jackson2MessageConverter(){
        return new Jackson2JsonMessageConverter();
    }
    @Bean
    public SimpleRabbitListenerContainerFactory rabbitListenerContainerFactory(
            ConnectionFactory connectionFactory, MessageConverter messageConverter) {
        SimpleRabbitListenerContainerFactory factory = new SimpleRabbitListenerContainerFactory();
        factory.setConnectionFactory(connectionFactory);
        factory.setMessageConverter(messageConverter);

        // 最多重试3次，初始1秒，每次翻倍，最大10秒
        factory.setRetryTemplate(RetryTemplate.builder()
                .maxAttempts(3)
                .exponentialBackoff(1000, 2.0, 10000)
                .build());
        return factory;
    }

//    @Bean
//    public FanoutExchange cacheRemoveFanout(){
//        return new FanoutExchange(CAFFEINE_REMOVE_FANOUT);
//    }
//    @Bean
//    public Queue cacheRemoveQueue(){
//        //开始匿名队列，什么叫匿名队列？就是满足这种，服务启动注册这个节点的queue，链接广播交换机，
//        return new AnonymousQueue();
//    }
//    @Bean
//    public Binding bind(@Qualifier("cacheRemoveFanout") FanoutExchange  exchange,
//                        @Qualifier("cacheRemoveQueue") Queue cacheRemoveQueue){
//        return BindingBuilder.bind(cacheRemoveQueue).to(exchange);
//    }

}
