package com.github.computer114514.oms.service.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.constant.OutboxConstant;
import com.github.computer114514.common.service.OutboxService;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.oms.service.entity.OrderEntity;
import com.github.computer114514.oms.service.mapper.OrderMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_ROUTE_KEY;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_DIRECT;

/**
 * 订单服务激活事务用的代理类
 */
@Service
@RequiredArgsConstructor
public class OrderMessageOutboxService extends ServiceImpl<OrderMapper, OrderEntity>  {
    private final OutboxService outboxService;

    /**
     * 保存订单实体和派送任务消息的代理方法
     */
    @Transactional(rollbackFor = Exception.class)//所有异常都要狠狠回滚，无脑设置Exception.class
    public void saveOrderEntityAndDispatchMission(OrderEntity orderEntity, DispatchTaskMsgDTO dispatchTaskMsgDTO) {
        //保存订单实体
        save(orderEntity);
        //同一个本地事务里写 outbox 消息
        outboxService.save(
                OutboxConstant.BIZ_ORDER_CREATE_DISPATCH_PICK_UP_TASK + ":" + orderEntity.getId(),
                COURIER_TASK_DIRECT,
                COURIER_TASK_CREATE_ROUTE_KEY,
                dispatchTaskMsgDTO);
    }

}
