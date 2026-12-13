package com.github.computer114514.oms.service.timer;

import cn.hutool.json.JSONUtil;
import com.github.computer114514.common.entity.OutboxEntity;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.mapper.OutboxMapper;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.ibatis.annotations.Update;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_ROUTE_KEY;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_EXCHANGE;

@Slf4j
@Component
@RequiredArgsConstructor
public class consumeMessageTimer {
    private final OutboxMapper outboxMapper;
    private final RabbitTemplate rabbitTemplate;
//    @Scheduled(fixedDelay = 10000)
    public void consumeMessageBox() {
        //在众多消息中取出未发送的消息
        List<OutboxEntity> outboxEntities = outboxMapper.selectPending(100);
        //发送到rabbit mq
        for (OutboxEntity outboxEntity : outboxEntities) {
            //获取到对应消息，先更新状态和过期时间
            int i = outboxMapper.claimMessage(outboxEntity.getId(), LocalDateTime.now().plusMinutes(3));
            //如果i=0，说明被其他线程抢占了
            if (i == 0) {
                continue;
            }
            //更新状态成功，这条消息归本实例发送
            try {
                DispatchTaskMsgDTO dispatchTaskMsgDTO = JSONUtil.toBean(outboxEntity.getPayload(), DispatchTaskMsgDTO.class);

                //发送消息：带上身份证，到broker才响应
                CorrelationData correlationData = new CorrelationData(outboxEntity.getId().toString());

                rabbitTemplate.convertAndSend(COURIER_TASK_EXCHANGE,COURIER_TASK_CREATE_ROUTE_KEY
                        ,dispatchTaskMsgDTO,correlationData);

                CorrelationData.Confirm confirm = correlationData.getFuture().get(5, TimeUnit.SECONDS);

                if(confirm.isAck()){
                    //标记成功
                    outboxMapper.markSent(outboxEntity.getId());
                }else{
                    throw new MyException("消息发送失败，错误信息为" + confirm.getReason());
                }
            } catch (Exception e) {
                int count = outboxMapper.markRetry(outboxEntity.getId(), LocalDateTime.now().plusSeconds(10), 3);
                if(count>0){
                    //如果更新成功，则记录错误日志
                    log.warn("id为{}的信息发送失败，错误信息为", outboxEntity.getId(),e);
                }
            }
        }
    }

    @Scheduled(fixedDelay = 600000)
    public void consumeClaimedMessageBox() {
        //找出过期且状态为3的信息，并更新
        outboxMapper.clearClaimedMessage();
    }
}
