package com.github.computer114514.dispatch.api.feign;
import com.github.computer114514.dispatch.domain.dto.TaskWaybillDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;

import java.util.List;

public interface TaskWayBillFeign {


    void addFreight2Task(long waybillId, long taskId);

        boolean has(long taskWaybillId);


    void saveBatch(List<TaskWaybillDTO> list);

    List<TaskWaybillDTO> getFreightListByTaskId(Long taskId);

}
