package com.github.computer114514.courier.service.service;

import com.github.computer114514.common.dto.BasePageDTO;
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

    /**
     * 取件并创建运输信息
     * @param pickUpDTO
     */
    void pickUpAndCreateTransportInfo(PickUpDTO pickUpDTO);

    void sendDispatchTaskMsg(DispatchTaskMsgDTO dispatchTaskMsgDTO);

    /**
     * 仅完成本地快递员任务，远程订单状态更新由 CourierTaskFlowService 编排
     */
    CourierTaskDTO dispatchLocal(DispatchDTO dispatchDTO);

    boolean hasTask(@NotBlank(message = "订单ID不能为空") String orderId, @NotNull(message = "任务类型不能为空") CourierTaskTypeEnum taskType);
}
