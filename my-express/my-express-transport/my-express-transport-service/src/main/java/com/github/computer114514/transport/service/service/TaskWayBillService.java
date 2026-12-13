package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;

import java.util.List;

public interface TaskWayBillService {
    void addFreight2Task(long waybillId, long taskId);

    boolean has(long taskWaybillId);

    void saveBatch(List<TaskWaybillDTO> list);

    List<TaskWaybillDTO> getFreightListByTaskId(Long taskId);

    void removeTaskWaybillByTaskId(Long taskId);
}
