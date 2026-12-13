package com.github.computer114514.transport.service.mq;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.dto.RouteMsgDTO;
import com.github.computer114514.transport.service.service.RouteService;
import com.github.computer114514.transport.service.service.TransportService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.github.computer114514.common.constant.RabbitMqConstant.ROUTE_PLAN_CREATE_QUEUE;
@Component
@Slf4j
public class rabbitListener {
    @Resource
    private TransportService transportService;
    @RabbitListener(queues = ROUTE_PLAN_CREATE_QUEUE)
    public void routePlan(RouteMsgDTO routeMsgDTO){
        log.info("接收到路线规划消息:订单号{}",routeMsgDTO.getOrderId());
        RouteDTO routeDTO = BeanUtil.copyProperties(routeMsgDTO, RouteDTO.class);
        //判空消息
        try {
            transportService.create(routeDTO);
        } catch (MyException e) {
            log.warn("路线规划业务校验未通过,orderId={},reason={}",
                    routeMsgDTO.getOrderId(), e.getMessage());
            //什么都不做，自动删除本条消息
        }catch (RuntimeException e) {
            log.error("路线规划错误!消息错误:{},消息内容:{}",e.getMessage(),routeMsgDTO);
            throw e;
        }
    }
}
