package com.github.computer114514.track.service.mq;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.track.service.service.TrackService;
import dto.RouteDTO;
import dto.RouteMsgDTO;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

import static com.github.computer114514.common.constant.RabbitMqConstant.ROUTE_PLAN_CREATE_QUEUE;

public class rabbitListener {
    @Resource
    private TrackService trackService;
//    @RabbitListener(queues = ROUTE_PLAN_CREATE_QUEUE)
    public void routePlan(RouteMsgDTO routeMsgDTO){
        System.out.println(routeMsgDTO);
        RouteDTO routeDTO = BeanUtil.copyProperties(routeMsgDTO, RouteDTO.class);
        trackService.create(routeDTO);
    }
}
