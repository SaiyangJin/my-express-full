package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface WayBillService {
    void generateWaybillByRoute(RouteDTO routeDTO);

    WayBillDTO getWaybillById(Long waybillId);

    boolean has(long waybillId);

    void onArrive(Long organId,Long waybillId);

    void onArriveList(List<Long> waybillIdList, Long organId);

    void setWaybillStatusList(List<Long> list, WaybillStatusEnum waybillStatusEnum);

    WayBillDTO getWaybillByOrderId(@NotNull(message="请输入订单Id！") String orderId);

    List<WayBillDTO> getBatch(List<Long> waybillIdList);
}
