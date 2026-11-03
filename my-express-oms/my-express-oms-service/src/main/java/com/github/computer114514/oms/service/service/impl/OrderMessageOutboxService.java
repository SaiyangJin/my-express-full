package com.github.computer114514.oms.service.service.impl;

import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.entity.OutboxEntity;
import com.github.computer114514.common.mapper.OutboxMapper;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.oms.service.entity.OrderEntity;
import com.github.computer114514.oms.service.mapper.OrderMapper;
import com.github.computer114514.oms.service.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

import static com.github.computer114514.common.constant.OutboxConstant.COURIER_TASK_CREATE;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_ROUTE_KEY;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_EXCHANGE;
import static com.github.computer114514.common.entity.OutboxEntity.STATUS_NEW;

/**
 * 订单服务激活事务用的代理类
 */
@Service
@RequiredArgsConstructor
public class OrderMessageOutboxService extends ServiceImpl<OrderMapper, OrderEntity>  {
    private final OutboxMapper outboxMapper;
    private final RabbitTemplate rabbitTemplate;

    /**
     * 保存订单实体和派送任务消息的代理方法
     */
    @Transactional(rollbackFor = Exception.class)//所有异常都要狠狠回滚，无脑设置Exception.class
    public void saveOrderEntityAndDispatchMission(OrderEntity orderEntity, DispatchTaskMsgDTO dispatchTaskMsgDTO) {
        //保存订单实体
        save(orderEntity);
        //开始构建本地事务实体类
        OutboxEntity outboxEntity = OutboxEntity.builder().bizType(COURIER_TASK_CREATE)
                .bizId(orderEntity.getId()) //bizId选用订单id，放重复
                .payload(JSONUtil.toJsonStr(dispatchTaskMsgDTO)) // 数据传递用json格式
                .status(STATUS_NEW)
                .nextRetryAt(null)
                .build();

        outboxMapper.insert(outboxEntity);
        //直接發送消息
//        rabbitTemplate.convertAndSend(COURIER_TASK_EXCHANGE,COURIER_TASK_CREATE_ROUTE_KEY,dispatchTaskMsgDTO);
    }
}
