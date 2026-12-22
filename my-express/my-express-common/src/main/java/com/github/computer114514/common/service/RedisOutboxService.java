package com.github.computer114514.common.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.computer114514.common.entity.RedisOutboxEntity;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.mapper.RedisOutboxMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Redis Outbox 写入助手。
 * 必须在业务本地事务中调用，保证业务数据和待执行动作原子提交。
 */
@Service
@RequiredArgsConstructor
@ConditionalOnClass({RedisTemplate.class, com.mysql.cj.jdbc.MysqlConnectionPoolDataSource.class})
public class RedisOutboxService {

    private final RedisOutboxMapper redisOutboxMapper;
    private final ObjectMapper objectMapper;

    public void save(String bizId, String action, Object payload) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new MyException("Redis Outbox消息序列化失败", e);
        }
        redisOutboxMapper.insert(RedisOutboxEntity.builder()
                .bizId(bizId)
                .action(action)
                .payload(json)
                .status(RedisOutboxEntity.STATUS_NEW)
                .build());
    }
}
