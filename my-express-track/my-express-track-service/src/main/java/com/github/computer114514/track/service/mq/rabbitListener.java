package com.github.computer114514.track.service.mq;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.track.api.TrackFeign;
import dto.RouteDTO;
import dto.RouteMsgDTO;
import enums.TrackExceptionEnum;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import static com.github.computer114514.common.constant.RabbitMqConstant.ROUTE_PLAN_CREATE_QUEUE;
@Component
@Slf4j
public class rabbitListener {
    @Resource
    private TrackFeign trackService;
    @RabbitListener(queues = ROUTE_PLAN_CREATE_QUEUE)
    public void routePlan(RouteMsgDTO routeMsgDTO){
        RouteDTO routeDTO = BeanUtil.copyProperties(routeMsgDTO, RouteDTO.class);
        //判空消息
        try {
            trackService.create(routeDTO);
        } catch (RuntimeException e) {
            log.error("消息错误:{},消息内容:{}", e.getMessage(),routeMsgDTO);
        }
    }
}
