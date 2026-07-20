package com.github.computer114514.web.driver.service;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.web.driver.vo.TransportTaskDetailVO;
import com.github.computer114514.web.driver.vo.TransportTaskVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface TransportTaskService {

    BasePageVO<TransportTaskVO> getPage(@NotNull(message="頁面數不能爲空") Integer pageNum, @NotNull(message="页码不能为空") Integer pageSize, @NotNull(message="请选择查询类型") DriverQueryTypeEnum driverQueryTypeEnum);

    TransportTaskDetailVO getTransportTaskDetail(@NotNull(message="id不能为空") Long taskId);
}
