package com.github.computer114514.courier.api.feign;

import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.dto.task.PickUpDTO;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface CourierTaskFeign {

    void dispatchCourierTask(CourierTaskDTO courierTaskDTO);

    List<CourierTaskDTO> getTaskListByQueryType(@NotNull Integer type);

    CourierTaskDTO getTaskById(Long id);

    void pickUp(PickUpDTO pickUpDTO);

    void sendDispatchTaskMsg(DispatchTaskMsgDTO dispatchTaskMsgDTO);
}
