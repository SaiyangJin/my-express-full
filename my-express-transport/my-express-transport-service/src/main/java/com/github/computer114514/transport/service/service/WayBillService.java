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

    /**
     * 运单到达organId机构，需要进行流转处理，确定"下一个机构"和“当前机构”
     * @param waybillIdList
     * @param organId
     */
    void onArriveList(List<Long> waybillIdList, Long organId);

    /**
     * 把id在list的所有运单的状态设置成Enum
     * @param list
     * @param waybillStatusEnum
     */
    void setWaybillStatusList(List<Long> list, WaybillStatusEnum waybillStatusEnum);

    WayBillDTO getWaybillByOrderId(@NotNull(message="请输入订单Id！") String orderId);

    List<WayBillDTO> getBatch(List<Long> waybillIdList);

    List<WayBillDTO> getWayBillListByIds(List<Long> wayBillIdList);

}
