package com.github.computer114514.courier.service.mq;

import cn.hutool.core.bean.BeanUtil;import com.github.computer114514.courier.api.feign.CourierTaskFeign;import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.context.annotation.Bean;
import org.springframework.stereotype.Component;

import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_QUEUE;
@Component
@Slf4j
public class CourierTaskListener {
    @Resource
    private CourierTaskFeign courierTaskFeign;
    @RabbitListener(queues = COURIER_TASK_CREATE_QUEUE)
    public void dispatchTaskListener(DispatchTaskMsgDTO dispatchTaskMsgDTO){
        CourierTaskDTO courierTaskDTO = BeanUtil.copyProperties(dispatchTaskMsgDTO, CourierTaskDTO.class);
        try{
            courierTaskFeign.dispatchCourierTask(courierTaskDTO);
        }catch(RuntimeException e){
            log.error("快递员任务分配出错!错误信息:{},DTO:{}",e.getMessage(),dispatchTaskMsgDTO);
        }
    }
}
