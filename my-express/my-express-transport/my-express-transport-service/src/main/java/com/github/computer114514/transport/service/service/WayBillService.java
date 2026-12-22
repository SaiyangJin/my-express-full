package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.dto.ArriveFreightPlanMsgDTO;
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
     * 运单到达机构后的流转：更新运单下一站，然后派件或把货物放入下一段 Redis 调度队列
     */
    void arriveFreightPlan(ArriveFreightPlanMsgDTO arriveFreightPlanMsgDTO);

    /**
     * 仅本地更新运单状态，返回涉及到的订单id列表；跨服务编排交给 WayBillFlowService
     * @param list
     * @param waybillStatusEnum
     */
    List<String> setWaybillStatusListLocal(List<Long> list, WaybillStatusEnum waybillStatusEnum);

    WayBillDTO getWaybillByOrderId(@NotNull(message="请输入订单Id！") String orderId);

    List<WayBillDTO> getBatch(List<Long> waybillIdList);

    /**
     * 根据任务ID查询运单列表（task_waybill JOIN waybill）。
     */
    List<WayBillDTO> getWayBillListByTaskId(Long taskId);

    List<WayBillDTO> getWayBillListByIds(List<Long> wayBillIdList);


    /**
     * 运单对应任务id号
     */
    String getTaskIdByWaybillId(Long waybillId);
}
