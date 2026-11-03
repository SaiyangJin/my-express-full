package com.github.computer114514.courier.service.service;

import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.dto.task.PickUpDTO;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface CourierTaskService {

    void dispatchCourierTask(CourierTaskDTO courierTaskDTO);

    List<CourierTaskDTO> getTaskListByQueryType(@NotNull Integer type, @NotNull Integer taskType);

    CourierTaskDTO getTaskById(Long id);

    void pickUp(PickUpDTO pickUpDTO);

    void sendDispatchTaskMsg(DispatchTaskMsgDTO dispatchTaskMsgDTO);

    CourierTaskDTO dispatch(DispatchDTO dispatchDTO);

    boolean hasTask(@NotBlank(message = "订单ID不能为空") String orderId, @NotNull(message = "任务类型不能为空") CourierTaskTypeEnum taskType);
}
