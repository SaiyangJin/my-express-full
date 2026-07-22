package com.github.computer114514.transport.service.service.impl;

import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.service.service.RouteService;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransportServiceImpl implements TransportFeign {

@Resource
private RouteService routeService;
@Resource
private WayBillService wayBillService;

    @Override
    public void create(RouteDTO routeDTO) throws RuntimeException{
        routeService.create(routeDTO);
    }

    @Override
    public WayBillDTO getWayBillById(Long waybillId) {
        return wayBillService.getWaybillById(waybillId);
    }

    @Override
    public boolean has(long waybillId) {
        return wayBillService.has(waybillId);
    }

    @Override
    public void waybillOnArriveList(List<Long> waybillIdList, Long organId) {
        wayBillService.onArriveList(waybillIdList,organId);
    }

//    @Override
//    public void generateWaybillByRoute(RouteDTO routeDTO) {
//
//    }
}
