package com.github.computer114514.transport.service.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.computer114514.transport.service.entity.MongoOutboxEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface MongoOutboxMapper extends BaseMapper<MongoOutboxEntity> {

    /**
     * 查询待执行的 Mongo 动作
     */
    @Select("""
            SELECT id,
                   biz_id        AS bizId,
                   action,
                   payload,
                   status,
                   retry_count   AS retryCount,
                   next_retry_at AS nextRetryAt,
                   create_time   AS createTime,
                   update_time   AS updateTime
            FROM mongo_message_outbox
            WHERE status = 0
              AND (next_retry_at IS NULL OR next_retry_at <= #{now})
            ORDER BY id
            LIMIT #{limit}
            """)
    List<MongoOutboxEntity> selectPending(@Param("limit") int limit, @Param("now") LocalDateTime now);

    /**
     * 乐观锁抢占：status 0 → 3，并写入持有过期时间
     */
    @Update("""
            UPDATE mongo_message_outbox
            SET status = 3, claimed_at = #{claimedAt}
            WHERE id = #{id}
              AND status = 0
            """)
    int claimMessage(@Param("id") Long id, @Param("claimedAt") LocalDateTime claimedAt);

    /**
     * 标记已执行
     */
    @Update("""
            UPDATE mongo_message_outbox
            SET status = 1,
                update_time = NOW()
            WHERE id = #{id}
              AND status = 3
            """)
    int markSent(@Param("id") Long id);

    /**
     * 执行失败：重试次数 + 1，达到最大次数后标记为失败
     */
    @Update("""
            UPDATE mongo_message_outbox
            SET status = CASE WHEN retry_count + 1 >= #{maxRetry} THEN 2 ELSE 0 END,
                retry_count = retry_count + 1,
                next_retry_at = #{nextRetryAt},
                update_time = NOW()
            WHERE id = #{id}
              AND status = 3
            """)
    int markRetry(@Param("id") Long id,
                  @Param("nextRetryAt") LocalDateTime nextRetryAt,
                  @Param("maxRetry") int maxRetry);

    /**
     * 回收持有超时（status=3 且 claimed_at 过期）的记录，重新置为待发送
     */
    @Update("""
            UPDATE mongo_message_outbox
            SET status = 0,
                update_time = NOW()
            WHERE status = 3
              AND claimed_at <= #{now}
            """)
    void clearClaimedMessage(@Param("now") LocalDateTime now);
}
