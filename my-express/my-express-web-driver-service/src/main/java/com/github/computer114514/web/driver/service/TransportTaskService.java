package com.github.computer114514.web.driver.service;

import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.web.driver.vo.TransportTaskArriveVO;
import com.github.computer114514.web.driver.vo.TransportTaskDetailVO;
import com.github.computer114514.web.driver.vo.TransportTaskStartTransportVO;
import com.github.computer114514.web.driver.vo.TransportTaskVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface TransportTaskService {
    /**
     * 分页查询运输任务
     * @param pageNum
     * @param pageSize
     * @param driverQueryTypeEnum
     * @return
     */
    BasePageVO<TransportTaskVO> getTransportTaskPage(@NotNull(message="頁面數不能爲空") Integer pageNum, @NotNull(message="页码不能为空")
    Integer pageSize, @NotNull(message="请选择查询类型") DriverQueryTypeEnum driverQueryTypeEnum);

    TransportTaskDetailVO getTransportTaskDetail(@NotNull(message="id不能为空") Long taskId);

    void startTransport(@Valid TransportTaskStartTransportVO transportTaskStartTransportVO);

    void arrive(@Valid TransportTaskArriveVO transportTaskArriveVO);

    void comeBackRegistry(Long taskId);

}
