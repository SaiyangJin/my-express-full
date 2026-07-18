package com.github.computer114514.transport.service.mq;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.dto.RouteMsgDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.github.computer114514.common.constant.RabbitMqConstant.ROUTE_PLAN_CREATE_QUEUE;
@Component
@Slf4j
public class rabbitListener {
    @Resource
    private TransportFeign transportFeign;
    @RabbitListener(queues = ROUTE_PLAN_CREATE_QUEUE)
    public void routePlan(RouteMsgDTO routeMsgDTO){
        RouteDTO routeDTO = BeanUtil.copyProperties(routeMsgDTO, RouteDTO.class);
        //判空消息
        try {
            transportFeign.create(routeDTO);
        } catch (RuntimeException e) {
            log.error("消息错误:{},消息内容:{}", e.getMessage(),routeMsgDTO);
        }
    }
}
