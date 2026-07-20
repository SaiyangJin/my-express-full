package com.github.computer114514.transport.api;

import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;

//有什么要实现的方法？
public interface TransportFeign {
    //规划路线
    void create(RouteDTO routeDTO);

    WayBillDTO getWayBillById(Long waybillId);

    boolean has(long waybillId);
    //根据路线生成运单
//    void generateWaybillByRoute(RouteDTO routeDTO);

    /**
     * 分配司机任务
     */
}