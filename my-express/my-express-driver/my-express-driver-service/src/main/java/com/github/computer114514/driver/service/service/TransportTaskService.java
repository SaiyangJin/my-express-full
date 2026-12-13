package com.github.computer114514.driver.service.service;

import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.driver.domain.dto.DriverDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskArriveDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskStartTransportDTO;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.transport.domain.dto.FreightDTO;

import java.util.List;

public interface TransportTaskService {
    //分配运输任务
    Long dispatchTransportTask(TransportTaskDTO transportTaskDTO);

    TransportTaskDTO getById(long taskId);

    boolean hasTask(long taskId);


    BasePageDTO<TransportTaskDTO> getPage(Integer pageNum, Integer pageSize, DriverQueryTypeEnum driverQueryTypeEnum);

    TransportTaskDTO getTransportTaskDetail(Long taskId);

    void startTransport(TransportTaskStartTransportDTO transportTaskStartTransportDTO);

    void arrive(TransportTaskArriveDTO transportTaskArriveDTO);

    void comeBackRegistry(Long taskId);

    void removeTask(Long taskId);
}
