package com.github.computer114514.driver.api.feign;

import com.github.computer114514.driver.domain.dto.TransportTaskDTO;

import java.util.List;

public interface TransportTaskFeign {
    //分配运输任务
    Long dispatchTransportTask(TransportTaskDTO transportTaskDTO);

    TransportTaskDTO getById(long taskId);

    boolean hasTask(long taskId);


}
