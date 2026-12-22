package com.github.computer114514.common.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.github.computer114514.common.entity.OutboxEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
@ConditionalOnClass({org.springframework.amqp.rabbit.core.RabbitTemplate.class, com.mysql.cj.jdbc.MysqlConnectionPoolDataSource.class})
public interface OutboxMapper extends BaseMapper<OutboxEntity> {

    /**
     * 查询待发送的消息。
     * 多实例部署时，消费端需要幂等；后续可改成 status=发送中 + SKIP LOCKED 抢占。
     * 这边status为0是乐观锁，获取到立刻设置为3发送中，防止并发重复获取
     */
    @Select("""
            SELECT id,
                   biz_id        AS bizId,
                   exchange,
                   routing_key   AS routingKey,
                   payload,
                   status,
                   retry_count   AS retryCount,
                   next_retry_at AS nextRetryAt,
                   create_time   AS createTime,
                   update_time   AS updateTime
            FROM message_outbox
            WHERE status = 0
              AND (next_retry_at IS NULL OR next_retry_at <= #{now})
            ORDER BY id
            LIMIT #{limit}
            """)
    List<OutboxEntity> selectPending(@Param("limit") int limit, @Param("now") LocalDateTime now);
    /**
     * 专门把对应id更新成status3，claimedAt的方法，status=0，乐观锁
     */
    @Update("""
            UPDATE message_outbox
            SET status = 3,claimed_at=#{claimedAt}
            WHERE id = #{id}
              AND status = 0
            """)
    int claimMessage(@Param("id") Long id, @Param("claimedAt") LocalDateTime claimedAt);

    /**
     * 标记已发送。
     * 带 status = 0 条件，乐观锁，避免并发重复标记。
     */
    @Update("""
            UPDATE message_outbox
            SET status = 1,
                update_time = NOW()
            WHERE id = #{id}
              AND status = 3
            """)

    int markSent(@Param("id") Long id);

    /**
     * 发送失败：重试次数 + 1。
     * 达到最大次数后标记为失败，不再自动重试。
     * 只有一个实例能修改对应数据
     */
    @Update("""
            UPDATE message_outbox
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

    @Update(
            """
            UPDATE message_outbox
            SET status=0,
                update_time = NOW()
            WHERE status = 3
            AND claimed_at <= #{now}
            """
    )
    void clearClaimedMessage(@Param("now") LocalDateTime now);
}
