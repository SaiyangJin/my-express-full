package com.github.computer114514.common.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.computer114514.common.entity.OutboxEntity;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.mapper.OutboxMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.stereotype.Service;

/**
 * MQ Outbox 写入助手。
 * 必须在业务本地事务中调用，保证业务数据和待发送消息原子提交。
 */
@Service
@RequiredArgsConstructor
@ConditionalOnClass({RabbitTemplate.class, com.mysql.cj.jdbc.MysqlConnectionPoolDataSource.class})
public class OutboxService {

    private final OutboxMapper outboxMapper;
    private final ObjectMapper objectMapper;

    public void save(String bizId, String exchange, String routingKey, Object payload) {
        String json;
        try {
            //使用 Jackson 序列化，兼容 Java record（Hutool 对 record 会序列化成 {}）
            json = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new MyException("Outbox消息序列化失败", e);
        }
        outboxMapper.insert(OutboxEntity.builder()
                .bizId(bizId)
                .exchange(exchange)
                .routingKey(routingKey)
                .payload(json)
                .status(OutboxEntity.STATUS_NEW)
                .build());
    }
}
