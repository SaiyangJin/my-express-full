package com.github.computer114514.courier.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchDTO;
import com.github.computer114514.courier.domain.dto.task.PickUpDTO;
import com.github.computer114514.courier.domain.dto.task.RouteMsgDTO;
import com.github.computer114514.courier.domain.enums.CourierTaskExceptionEnum;
import com.github.computer114514.courier.service.CourierTaskService;
import com.github.computer114514.courier.vo.*;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static com.github.computer114514.common.constant.RabbitMqConstant.*;

@Service
@Slf4j
public class CourierTaskWebServiceImpl  implements CourierTaskService {
    @Resource
    private CourierFeign courierFeign;
    @Resource
    private OrderFeign orderFeign;
    @Resource
    private RabbitTemplate rabbitTemplate;
    @Override
    public BasePageVO<CourierTaskSimpleVO> getUnPicked(@NotNull Integer type, @NotNull Integer taskType) {
        List<CourierTaskDTO> courierCreateTaskDTOS = courierFeign.getTaskListByQueryType(type,taskType);

        List<CourierTaskSimpleVO> courierTaskVOS= courierCreateTaskDTOS.stream().map(
                (one) -> BeanUtil.copyProperties(one, CourierTaskSimpleVO.class)
        ).toList();

        int size = courierTaskVOS.size();

        BasePageVO<CourierTaskSimpleVO> courierTaskVOBasePageVO = new BasePageVO<>();
        courierTaskVOBasePageVO.setCount((long) size);
        courierTaskVOBasePageVO.setList(courierTaskVOS);

        return courierTaskVOBasePageVO;
    }

    @Override
    public void dispatchCourierTask(@Valid CourierTaskDispatchVO courierTaskDispatchVO) {
        CourierTaskDTO courierCreateTaskDTO = BeanUtil.copyProperties(courierTaskDispatchVO, CourierTaskDTO.class);
        courierFeign.dispatchCourierTask(courierCreateTaskDTO);
    }

    @Override
    public CourierTaskVO getTaskDetail(Long id) {
        //1,获取任务
        CourierTaskDTO courierTaskDTO = courierFeign.getTaskById(id);
        //2,拷贝返回
        return BeanUtil.copyProperties(courierTaskDTO, CourierTaskVO.class);
    }

    @Override
    @Transactional
    public void pickUp(PickUpVO pickUpVO) {
        PickUpDTO pickUpDTO = BeanUtil.copyProperties(pickUpVO, PickUpDTO.class);
        //1,快递员取件
        courierFeign.pickUp(pickUpDTO);
        //2,获取对应的订单信息
        CourierTaskDTO courierTaskDTO = courierFeign.getTaskById(pickUpVO.getTaskId());
        //3,订单状态设置
        String orderId = courierTaskDTO.getOrderId();
        orderFeign.onPickUp(orderId,pickUpVO.getWeight(),pickUpVO.getVolume());
        OrderDTO orderDTO = orderFeign.getByOrderId(orderId);
        //4,接着，发消息路线规划哦。
        RouteMsgDTO routeMsgDTO = new RouteMsgDTO();
        routeMsgDTO.setStartId(orderDTO.getSenderOrganId());
        routeMsgDTO.setEndId(orderDTO.getReceiverOrganId());
        routeMsgDTO.setOrderId(orderId);
        rabbitTemplate.convertAndSend(ROUTE_PLAN_EXCHANGE,ROUTE_PLAN_CREATE_ROUTE_KEY,routeMsgDTO);
    }

    @Override
    public void dispatch(DispatchVO dispatchVO) {
        DispatchDTO dispatchDTO = BeanUtil.copyProperties(dispatchVO, DispatchDTO.class);
        CourierTaskDTO courierTaskDTO =courierFeign.dispatch(dispatchDTO);
        //然后完成订单任务
        orderFeign.setOrderStatus(courierTaskDTO.getOrderId(), OrderStatusEnum.COMPLETED);
    }
}
