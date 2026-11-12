package com.github.computer114514.courier.service.mq;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.service.service.CourierTaskService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.core.Message;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_QUEUE;
import static com.github.computer114514.common.constant.RabbitMqConstant.DLQ_COURIER;

/**
 * 消费数据类
 */
@Slf4j
@RequiredArgsConstructor
public class consumeDLQ {
    private final RabbitTemplate rabbitTemplate;
    private final CourierTaskService courierTaskService;

    /**
     * 消费死信队列中的数据
     */
    public void consumeCourierDLQ()  {
        // 获取本地要消费的消息数量。
        Long total = rabbitTemplate.execute(channel -> channel.messageCount(DLQ_COURIER));

        // 取出请求头获取到重试次数
        if(ObjectUtil.isNull(total)){
            return;
        }
        //API: 往某队列拉取数据
        for (int i = 0; i < total; i++) {
            //获取message数据
            Message message = rabbitTemplate.receive(DLQ_COURIER);
            //判空
            if (ObjectUtil.isNull(message)) {
                continue;
            }

            //获取重试次数
            Integer retryCount =Convert.toInt(message.getMessageProperties().getHeaders().getOrDefault("RETRY_COUNT", 0));
            //getBody获得的是byte[],需要用utf-8转化才能变成字符串
            String string = new String(message.getBody(), StandardCharsets.UTF_8);
            //把重试次数放进去
            message.getMessageProperties().getHeaders().put("RETRY_COUNT", retryCount + 1);
            try {
                //将 json 字符串转换为对象
                DispatchTaskMsgDTO bean = JSONUtil.toBean(string, DispatchTaskMsgDTO.class);
                //将对象转换为 CourierTaskDTO
                CourierTaskDTO courierTaskDTO = BeanUtil.copyProperties(bean, CourierTaskDTO.class);
                //设置重试次数
                courierTaskService.dispatchCourierTask(courierTaskDTO);
                //走到这里说明成功，ack，删除消息
            } catch (Exception e) {
                //如果再次处理失败,看retrycount，如果重试次数大于了3，直接放到永久删除队列
                if (retryCount+1 >= 3) {
                    //直接放到永久删除队列
                    continue;
                }
                //尝试放回去
                try {
                    rabbitTemplate.send(DLQ_COURIER, message);
                } catch (AmqpException ex) {
                    //如果发信息失败，我想不到该干什么
                    log.error("到队列{}信息发送失败,错误json:{},异常信息：", DLQ_COURIER, string, ex);
                }
            }

        }
    }
}
