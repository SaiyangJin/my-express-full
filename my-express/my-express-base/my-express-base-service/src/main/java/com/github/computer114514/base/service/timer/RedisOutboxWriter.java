package com.github.computer114514.base.service.timer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.computer114514.common.constant.OutboxConstant;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.transport.domain.dto.FreightPushMsgDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.serializer.RedisSerializer;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.List;

/**
 * Redis 类型的 outbox 消息执行器。
 * routingKey 存动作名，payload 是该动作的 JSON 参数。
 * 用 Lua 把"写入 + 幂等标记"合成一个原子操作，中继重试不会重复入队。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RedisOutboxWriter {

    private final RedisTemplate<String, Object> redisTemplate;
    private final StringRedisTemplate stringRedisTemplate;
    private final ObjectMapper objectMapper;

    private static final String FREIGHT_A2B_KEYS = "freight_A2B_keys";
    //这个运单推入标记（Hash），用于防止redis成功，但是因为崩溃，mysql端记录没有标记记录发送成功的极端情况，幂等防止重复消费
    //Hash field = waybillId:freight:{from}:{to}（运单+起止点），value = 过期时间戳（毫秒）
    public static final String FREIGHT_PUSH_DONE = "freight:outbox:done";
    //标记保留一个物流运输周期（最慢 1 周），到期由 FreightPushDoneCleanupTask 清理
    private static final long FREIGHT_PUSH_DONE_EXPIRE_MS = Duration.ofDays(7).toMillis();

    /**
     * KEYS[1] = freight_A2B_keys
     * KEYS[2] = 已完成入队标记 Hash
     * KEYS[3] = 目标 freight:{from}:{to}
     * ARGV[1] = 幂等 field：waybillId:freight:{from}:{to}
     * ARGV[2] = FreightDTO 的 Redis 序列化 JSON（与 RedisTemplate value 序列化器产出一致）
     * ARGV[3] = 过期时间戳（毫秒，= 入队时间 + 7 天）
     */
    private static final DefaultRedisScript<Long> FREIGHT_PUSH_SCRIPT = new DefaultRedisScript<>("""
            if redis.call('HEXISTS', KEYS[2], ARGV[1]) == 1 then
                return 0
            end
            redis.call('SADD', KEYS[1], KEYS[3])
            redis.call('LPUSH', KEYS[3], ARGV[2])
            redis.call('HSET', KEYS[2], ARGV[1], ARGV[3])
            return 1
            """, Long.class);

    public void handle(String action, String payload) {
        if (OutboxConstant.REDIS_ACTION_FREIGHT_PUSH.equals(action)) {
            pushFreight(payload);
            return;
        }
        throw new MyException("不支持的Redis outbox动作: " + action);
    }

    private void pushFreight(String payload) {
        FreightPushMsgDTO msg;
        try {
            msg = objectMapper.readValue(payload, FreightPushMsgDTO.class);
        } catch (JsonProcessingException e) {
            throw new MyException("Freight outbox消息反序列化失败", e);
        }
        FreightDTO freightDTO = msg.getFreightDTO();
        //幂等 field = 运单id + 目标队列key（含起止机构），同一运单不同运输段互不影响
        String doneField = freightDTO.getWaybillId() + ":" + msg.getKey();
        long expireAt = System.currentTimeMillis() + FREIGHT_PUSH_DONE_EXPIRE_MS;
        Long result = stringRedisTemplate.execute(
                FREIGHT_PUSH_SCRIPT,
                List.of(FREIGHT_A2B_KEYS, FREIGHT_PUSH_DONE, msg.getKey()),
                doneField,
                toRedisValueJson(freightDTO),
                String.valueOf(expireAt));
        if (result != null && result == 0L) {
            log.info("运单{}该路段货物已推送过，跳过重复入队, key={}", freightDTO.getWaybillId(), msg.getKey());
        }
    }

    /**
     * 用 RedisTemplate 的 value 序列化器生成带 @class 类型信息的 JSON，
     * 保证 TruckPlanJob 用 RedisTemplate.rightPop 能反序列化回 FreightDTO。
     */
    @SuppressWarnings("unchecked")
    private String toRedisValueJson(FreightDTO freightDTO) {
        RedisSerializer<Object> valueSerializer =
                (RedisSerializer<Object>) redisTemplate.getValueSerializer();
        return new String(valueSerializer.serialize(freightDTO), StandardCharsets.UTF_8);
    }
}
