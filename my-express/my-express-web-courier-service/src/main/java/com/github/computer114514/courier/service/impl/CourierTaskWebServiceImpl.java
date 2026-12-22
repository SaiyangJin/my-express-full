package com.github.computer114514.courier.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchDTO;
import com.github.computer114514.courier.domain.dto.task.PickUpDTO;
import com.github.computer114514.courier.service.CourierTaskService;
import com.github.computer114514.courier.vo.*;
import com.github.computer114514.oms.api.feign.OrderFeign;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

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
        //1,根据类型和taskid获取当前快递员任务列表
        List<CourierTaskDTO> courierCreateTaskDTOS = courierFeign.getTaskListByQueryType(type,taskType);

        //2,拷贝数据对象，整合成CourierTaskSimpleVO
        List<CourierTaskSimpleVO> courierTaskVOS= courierCreateTaskDTOS.stream().map(
                (one) -> BeanUtil.copyProperties(one, CourierTaskSimpleVO.class)
        ).toList();

        //3,设置分页数据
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
    public void pickUp(PickUpVO pickUpVO) {
        PickUpDTO pickUpDTO = BeanUtil.copyProperties(pickUpVO, PickUpDTO.class);
        courierFeign.pickUpAndCreateTransportInfo(pickUpDTO);
    }

    @Override
    public void dispatch(DispatchVO dispatchVO) {
        DispatchDTO dispatchDTO = BeanUtil.copyProperties(dispatchVO, DispatchDTO.class);
        courierFeign.dispatch(dispatchDTO);
    }
}
