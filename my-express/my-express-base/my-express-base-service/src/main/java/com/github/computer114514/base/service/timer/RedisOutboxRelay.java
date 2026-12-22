package com.github.computer114514.base.service.timer;

import com.github.computer114514.common.entity.RedisOutboxEntity;
import com.github.computer114514.common.mapper.RedisOutboxMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Redis Outbox 中继：扫描 redis_message_outbox 表，执行对应的 Redis 动作。
 * 与 MQ 中继一样只在 base-service 运行一个实例。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisOutboxRelay {

    private final RedisOutboxMapper redisOutboxMapper;
    private final RedisOutboxWriter redisOutboxWriter;

    @Scheduled(fixedDelay = 10000)
    public void consumeRedisMessageBox() {
        List<RedisOutboxEntity> outboxEntities = redisOutboxMapper.selectPending(100, LocalDateTime.now());
        for (RedisOutboxEntity outboxEntity : outboxEntities) {
            int i = redisOutboxMapper.claimMessage(outboxEntity.getId(), LocalDateTime.now().plusMinutes(3));
            if (i == 0) {
                continue;
            }
            try {
                redisOutboxWriter.handle(outboxEntity.getAction(), outboxEntity.getPayload());
                redisOutboxMapper.markSent(outboxEntity.getId());
            } catch (Exception e) {
                int count = redisOutboxMapper.markRetry(outboxEntity.getId(), LocalDateTime.now().plusSeconds(10), 3);
                if (count > 0) {
                    log.warn("redis outbox id为{}的信息执行失败，错误信息为", outboxEntity.getId(), e);
                }
            }
        }
    }

    @Scheduled(fixedDelay = 600000)
    public void clearClaimedRedisMessages() {
        redisOutboxMapper.clearClaimedMessage(LocalDateTime.now());
    }
}
