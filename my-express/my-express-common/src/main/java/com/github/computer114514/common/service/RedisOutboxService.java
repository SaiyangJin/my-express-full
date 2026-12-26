package com.github.computer114514.common.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.computer114514.common.entity.RedisOutboxEntity;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.mapper.RedisOutboxMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

/**
 * Redis Outbox 写入助手。
 * 必须在业务本地事务中调用，保证业务数据和待执行动作原子提交。
 */
@Slf4j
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
        try {
            redisOutboxMapper.insert(RedisOutboxEntity.builder()
                    .bizId(bizId)
                    .action(action)
                    .payload(json)
                    .status(RedisOutboxEntity.STATUS_NEW)
                    .build());
        } catch (DuplicateKeyException e) {
            //唯一键冲突说明该业务动作已经写入过待办（重复消息/重试），幂等忽略，不连累业务事务回滚
            log.info("Redis outbox 重复写入，已忽略, bizId={}, action={}", bizId, action);
        }
    }
}
