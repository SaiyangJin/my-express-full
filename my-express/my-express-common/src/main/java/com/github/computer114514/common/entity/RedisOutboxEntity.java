package com.github.computer114514.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Redis 本地消息表（Outbox）
 * 和业务数据在同一个 MySQL 事务里写入，事务提交后由定时任务执行对应的 Redis 动作。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("redis_message_outbox")
public class RedisOutboxEntity {

    public static final int STATUS_NEW = 0;
    public static final int STATUS_SENT = 1;
    public static final int STATUS_FAILED = 2;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 业务主键，和 action 一起作为幂等键
     */
    private String bizId;

    /**
     * Redis 动作名，例如 freight.push
     */
    private String action;

    /**
     * 动作参数，JSON
     */
    private String payload;

    /**
     * 0-待发送，1-已发送，2-失败
     */
    private Integer status;

    /**
     * 已重试次数
     */
    private Integer retryCount;

    private LocalDateTime claimedAt;

    /**
     * 下一次重试时间
     */
    private LocalDateTime nextRetryAt;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
