package com.github.computer114514.courier.service.mq;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.service.service.CourierTaskService;
import com.rabbitmq.client.AMQP;
import com.rabbitmq.client.GetResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.core.MessageDeliveryMode;
import org.springframework.amqp.core.MessageProperties;
import org.springframework.amqp.rabbit.connection.CorrelationData;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static com.github.computer114514.common.constant.RabbitMqConstant.*;

/**
 * 消费数据类
 */
@Slf4j
@RequiredArgsConstructor
@Component
public class ConsumeDLQ {
    private final RabbitTemplate rabbitTemplate;
    private final CourierTaskService courierTaskService;

    /**
     * 消费死信队列中的数据
     */
    public void consumeCourierDLQ()  {
        // 获取本地要消费的消息数量。
        Long total = rabbitTemplate.execute(channel -> channel.messageCount(DLQ_COURIER_TASK));

        // 取出请求头获取到重试次数
        if(ObjectUtil.isNull(total)){
            return;
        }

        //API: 往某队列拉取数据
        for (int i = 0; i < total; i++) {
            rabbitTemplate.execute(channel -> {

                    //这样获取可以手动 ack
                    GetResponse getResponse = channel.basicGet(DLQ_COURIER_TASK, false);

                    //判空
                    if (ObjectUtil.isNull(getResponse)) {
                        return null;
                    }

                    //tag 是用来手动管理ack的
                    long tag = getResponse.getEnvelope().getDeliveryTag();

                    //获取重试次数
                    Map<String, Object> headers = new HashMap<>(getResponse.getProps().getHeaders());
                    Integer retryCount =Convert.toInt(headers.getOrDefault("RETRY_COUNT", 0));

                    //getBody获得的是byte[],需要用utf-8转化才能变成字符串
                    String string = new String(getResponse.getBody(), StandardCharsets.UTF_8);

                    //把重试次数放进去
                    headers.put("RETRY_COUNT", retryCount + 1);

                    //放进去


                    try {
                        //将 json 字符串转换为对象
                        DispatchTaskMsgDTO bean = JSONUtil.toBean(string, DispatchTaskMsgDTO.class);

                        //将对象转换为 CourierTaskDTO
                        CourierTaskDTO courierTaskDTO = BeanUtil.copyProperties(bean, CourierTaskDTO.class);

                        //设置重试次数
                        courierTaskService.dispatchCourierTask(courierTaskDTO);

                        //走到这里说明成功，ack，删除消息
                        channel.basicAck(tag,false);
                    } catch (Exception e) {
                        try {
                            //重新放进 DLQ

                            //如果再次处理失败,看 retryCount，如果重试次数大于了3，直接放到永久删除队列
                            if (retryCount+1 >= 3) {
                                //直接放到永久删除队列
                                 sendMessageBack(COURIER_TASK_DELETE_QUEUE, getResponse, headers);
                                channel.basicAck(tag,false);
                                return null;
                            }
                            //重新放进 DLQ
                            sendMessageBack(DLQ_COURIER_TASK, getResponse,headers);
                            //ack，删除消息
                            channel.basicAck(tag,false);
                        } catch (Exception ex) {
                            log.error("到队列{}信息发送失败,错误json:{},异常信息：", DLQ_COURIER_TASK, string, ex);
                            channel.basicNack(tag, false, true);
                        }
                    }
                    return null;
                });
        }
    }

    private void sendMessageBack(String courierDeleteQueue, GetResponse getResponse, Map<String, Object> headers) throws Exception {
        //保证 publisher 接收
        CorrelationData correlation = new CorrelationData(UUID.randomUUID().toString());
//        rabbitTemplate.convertAndSend(DLX_EXCHANGE, courierDeleteQueue, string, correlation);

        //发送消息
        Message message = new Message(getResponse.getBody(), toMessageProperties(getResponse.getProps() ,headers));

        //发送带请求头的信息
        rabbitTemplate.send("",courierDeleteQueue, message,correlation);

        //publisher 确认
        CorrelationData.Confirm confirm = correlation.getFuture().get(3, TimeUnit.SECONDS);

        // 检查 broker 能否接收到消息
        if (!confirm.isAck()) {
            throw new AmqpException("回写 DLQ 未被 broker 确认");
        }

        // 检查 broker能否路由本消息
        if (correlation.getReturned() != null) {
            throw new MyException("消息无法路由，exchange=" + correlation.getReturned().getExchange()
                    + ", routingKey=" + correlation.getReturned().getRoutingKey());
        }
    }

    //将BasicProperties转化为MessageProperties，带上请求头属性
    private MessageProperties toMessageProperties(AMQP.BasicProperties source, Map<String, Object> headers) {
        MessageProperties target = new MessageProperties();

        // 消息内容类型，JSON 转换器依赖这个
        target.setContentType(source.getContentType());
        target.setContentEncoding(source.getContentEncoding());

        // 重试次数、x-death 等都在 headers 里，必须复制
        target.setHeaders(headers);

        // 消息持久化模式
        if (source.getDeliveryMode() != null) {
            target.setDeliveryMode(
                    MessageDeliveryMode.fromInt(source.getDeliveryMode()));
        }

        target.setPriority(source.getPriority());
        target.setMessageId(source.getMessageId());
        target.setCorrelationId(source.getCorrelationId());
        target.setTimestamp(source.getTimestamp());

        return target;
    }
}
