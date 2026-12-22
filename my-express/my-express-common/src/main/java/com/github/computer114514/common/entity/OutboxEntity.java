package com.github.computer114514.common.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;

import java.time.LocalDateTime;

/**
 * 本地消息表（Outbox）
 * 和业务数据在同一个事务里写入，事务外由定时任务发送。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
//只有有rabbit依赖和mysql依赖，才加载
@ConditionalOnClass({org.springframework.amqp.rabbit.core.RabbitTemplate.class, com.mysql.cj.jdbc.MysqlConnectionPoolDataSource.class})
@TableName("message_outbox")
public class OutboxEntity {

    public static final int STATUS_NEW = 0;
    public static final int STATUS_SENT = 1;
    public static final int STATUS_FAILED = 2;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 业务主键，例如 orderId，和 exchange、routingKey 一起作为幂等键
     */
    private String bizId;

    /**
     * 目标交换机
     */
    private String exchange;

    /**
     * 路由键
     */
    private String routingKey;

    /**
     * 消息内容，JSON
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
