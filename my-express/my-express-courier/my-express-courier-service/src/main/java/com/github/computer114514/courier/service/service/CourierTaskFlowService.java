package com.github.computer114514.courier.service.service;

import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchDTO;

/**
 * 快递员任务跨服务编排：完成派件任务并同步完成订单。
 */
public interface CourierTaskFlowService {

    CourierTaskDTO dispatch(DispatchDTO dispatchDTO);
}
