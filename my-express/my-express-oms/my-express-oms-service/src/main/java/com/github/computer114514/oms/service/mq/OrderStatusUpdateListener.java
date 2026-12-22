package com.github.computer114514.oms.service.mq;

import com.github.computer114514.oms.domain.dto.OrderPickedUpUpdateMsg;
import com.github.computer114514.oms.service.service.OrderService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.github.computer114514.common.constant.RabbitMqConstant.ORDER_PICK_UP_UPDATE_QUEUE;

@Slf4j
@Component
public class OrderStatusUpdateListener {

    @Resource
    private OrderService orderService;

    @RabbitListener(queues = ORDER_PICK_UP_UPDATE_QUEUE)
    public void onOrderPickedUp(OrderPickedUpUpdateMsg msg) {
        log.info("接收到订单取件状态更新消息: orderId={}, weight={}, volume={}",
                msg.orderId(), msg.weight(), msg.volume());
        orderService.onPickUp(msg.orderId(), msg.weight(), msg.volume());
    }
}
