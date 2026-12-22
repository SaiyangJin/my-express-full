package com.github.computer114514.transport.service.outbox;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.transport.service.entity.MongoOutboxEntity;
import com.github.computer114514.transport.service.mapper.MongoOutboxMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/**
 * Mongo Outbox 写入助手。
 * 必须在业务本地事务中调用，保证业务数据和待执行动作原子提交。
 */
@Service
@RequiredArgsConstructor
public class MongoOutboxService {

    private final MongoOutboxMapper mongoOutboxMapper;
    private final ObjectMapper objectMapper;

    public void save(String bizId, String action, Object payload) {
        String json;
        try {
            json = objectMapper.writeValueAsString(payload);
        } catch (JsonProcessingException e) {
            throw new MyException("Mongo Outbox消息序列化失败", e);
        }
        mongoOutboxMapper.insert(MongoOutboxEntity.builder()
                .bizId(bizId)
                .action(action)
                .payload(json)
                .status(MongoOutboxEntity.STATUS_NEW)
                .build());
    }
}
