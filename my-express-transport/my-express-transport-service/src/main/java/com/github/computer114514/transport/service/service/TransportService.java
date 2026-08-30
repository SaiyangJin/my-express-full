package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.dto.AmapGeoCodeResult;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;

import java.util.List;

//有什么要实现的方法？
public interface TransportService {
    //规划路线
    void create(RouteDTO routeDTO);

    WayBillDTO getWayBillById(Long waybillId);

    boolean has(long waybillId);
    //根据路线生成运单

    /**
     * 到达改变运单状态
     */
    void waybillOnArriveList(List<Long> waybillIdList,Long organId);


    void setWaybillStatusList(List<Long> list, WaybillStatusEnum waybillStatusEnum);

    void saveTaskWaybillBatch(List<TaskWaybillDTO> list);

    List<TaskWaybillDTO> getFreightListByTaskId(Long taskId);

    AmapGeoCodeResult geoCode(String address);

    List<WayBillDTO> getBatch(List<Long> waybillIdList);
}