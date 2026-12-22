package com.github.computer114514.driver.service.service;

import com.github.computer114514.driver.domain.dto.TransportTaskStartTransportDTO;

/**
 * 运输任务跨服务编排：
 * 负责组合 driver 本地状态更新、transport 运单状态更新、base 车辆状态更新等跨服务写流程。
 */
public interface TransportTaskFlowService {

    void startTransport(TransportTaskStartTransportDTO transportTaskStartTransportDTO);

    void comeBackRegistry(Long taskId);
}
