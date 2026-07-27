package com.github.computer114514.courier.service.service;

import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.dto.task.PickUpDTO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface CourierTaskService {

    void dispatchCourierTask(CourierTaskDTO courierTaskDTO);

    List<CourierTaskDTO> getTaskListByQueryType(@NotNull Integer type, @NotNull Integer taskType);

    CourierTaskDTO getTaskById(Long id);

    void pickUp(PickUpDTO pickUpDTO);

    void sendDispatchTaskMsg(DispatchTaskMsgDTO dispatchTaskMsgDTO);

    CourierTaskDTO dispatch(DispatchDTO dispatchDTO);
}
