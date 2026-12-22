package com.github.computer114514.base.service.timer;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.HashOperations;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 清理 freight:outbox:done 中已过期的幂等标记。
 * 用 HSCAN 分批扫描，避免 HGETALL / KEYS 阻塞 Redis。
 * 清理周期默认 1 天，可按订单量和内存余量调整（内存紧/订单多就调短）。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class FreightPushDoneCleanupTask {

    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 清理周期：1 天（毫秒）
     */
    private static final long CLEAN_INTERVAL_MS = 24 * 60 * 60 * 1000L;

    /**
     * 每次 HSCAN 的 COUNT 提示值，分批扫描
     */
    private static final long SCAN_COUNT = 500;

    @Scheduled(fixedDelay = CLEAN_INTERVAL_MS)
    public void cleanExpiredDoneMarkers() {
        long now = System.currentTimeMillis();
        long scanned = 0;
        long deleted = 0;
        HashOperations<String, String, String> hashOps = stringRedisTemplate.opsForHash();
        ScanOptions options = ScanOptions.scanOptions()
                .match("*")
                .count(SCAN_COUNT)
                .build();
        try (Cursor<Map.Entry<String, String>> cursor =
                     hashOps.scan(RedisOutboxWriter.FREIGHT_PUSH_DONE, options)) {
            while (cursor.hasNext()) {
                Map.Entry<String, String> entry = cursor.next();
                scanned++;
                try {
                    long expireAt = Long.parseLong(entry.getValue());
                    if (expireAt <= now) {
                        hashOps.delete(RedisOutboxWriter.FREIGHT_PUSH_DONE, entry.getKey());
                        deleted++;
                    }
                } catch (NumberFormatException e) {
                    log.warn("freight:outbox:done 标记值非法, field={}, value={}", entry.getKey(), entry.getValue());
                }
            }
        } catch (Exception e) {
            log.error("清理 freight:outbox:done 过期标记失败", e);
        }
        log.info("清理 freight:outbox:done 完成, 扫描={}, 删除={}", scanned, deleted);
    }
}
