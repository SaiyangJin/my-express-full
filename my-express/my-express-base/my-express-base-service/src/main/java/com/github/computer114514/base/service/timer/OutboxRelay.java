package com.github.computer114514.base.service.timer;

import cn.hutool.core.util.StrUtil;
import com.github.computer114514.common.entity.OutboxEntity;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.mapper.OutboxMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * Outbox 消息中继：扫描 message_outbox 表，把待发送消息投递到 RabbitMQ。
 * 所有服务共用同一个库，因此只在 base-service 中运行一个实例即可。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxRelay {
    private final OutboxMapper outboxMapper;
    private final RabbitTemplate rabbitTemplate;

    @Scheduled(fixedDelay = 10000)
    public void consumeMessageBox() {
        //在众多消息中取出未发送的消息
        List<OutboxEntity> outboxEntities = outboxMapper.selectPending(100, LocalDateTime.now());
        //发送到rabbit mq
        for (OutboxEntity outboxEntity : outboxEntities) {
            //尝试获取到对应消息，更新状态为3，和租约过期时间
            int i = outboxMapper.claimMessage(outboxEntity.getId(), LocalDateTime.now().plusMinutes(3));
            //如果i=0，说明被其他线程抢占了
            if (i == 0) {
                continue;
            }
            //更新状态成功，这条消息归本实例发送
            try {
                if (StrUtil.isBlank(outboxEntity.getExchange())
                        || StrUtil.isBlank(outboxEntity.getRoutingKey())) {
                    throw new MyException("outbox消息缺少exchange或routingKey, id=" + outboxEntity.getId());
                }

                MessageProperties properties = new MessageProperties();
                properties.setContentType(MessageProperties.CONTENT_TYPE_JSON);
                properties.setDeliveryMode(MessageDeliveryMode.PERSISTENT);
                Message message = new Message(
                        outboxEntity.getPayload().getBytes(StandardCharsets.UTF_8), properties);

                //发送消息：带上身份证，到broker才响应
                CorrelationData correlationData = new CorrelationData(outboxEntity.getId().toString());

                rabbitTemplate.send(outboxEntity.getExchange(),
                        outboxEntity.getRoutingKey(), message, correlationData);

                CorrelationData.Confirm confirm = correlationData.getFuture().get(5, TimeUnit.SECONDS);

                if (!confirm.isAck())
                    throw new MyException("消息发送失败，错误信息为" + confirm.getReason() + "消息信息:" + message);
                // 检查 broker能否路由本消息
                if (correlationData.getReturned() != null)
                    throw new MyException("消息无法路由，exchange=" + correlationData.getReturned().getExchange()
                            + ", routingKey=" + correlationData.getReturned().getRoutingKey()+"消息信息:"+message);
                
                //标记成功
                outboxMapper.markSent(outboxEntity.getId());
            } catch (Exception e) {
                int count = outboxMapper.markRetry(outboxEntity.getId(), LocalDateTime.now().plusSeconds(10), 3);
                if (count > 0) {
                    //如果更新成功，则记录错误日志
                    log.warn("id为{}的信息发送失败，错误信息为", outboxEntity.getId(), e);
                }
            }
        }
    }

    @Scheduled(fixedDelay = 600000)
    public void consumeClaimedMessageBox() {
        //找出过期且状态为3的信息，并更新
        outboxMapper.clearClaimedMessage(LocalDateTime.now());
    }
}
