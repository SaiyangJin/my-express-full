package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.AmapGeoCodeResult;
import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import com.github.computer114514.transport.service.service.RouteService;
import com.github.computer114514.transport.service.service.TaskWayBillFeign;
import com.github.computer114514.transport.service.service.TransportService;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TransportServiceImpl implements TransportService {

@Resource
private RouteService routeService;
@Resource
private WayBillService wayBillService;
@Resource
private TaskWayBillFeign taskWayBillFeign;
@Resource
private TransportFeign transportFeign;

    @Override
    public void create(RouteDTO routeDTO) throws RuntimeException{
        //规划并创建路线
        RouteDTO newRouteDTO=routeService.create(routeDTO);
        //路线规划完，根据路线订单转运单
        wayBillService.generateWaybillByRoute(newRouteDTO);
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

    @Override
    public void setWaybillStatusList(List<Long> list, WaybillStatusEnum waybillStatusEnum) {
        WaybillStatusEnum waybillStatusEnum1 = WaybillStatusEnum.valueOf(waybillStatusEnum.name());
        if(ObjectUtil.isEmpty(waybillStatusEnum1)){
            return;
        }
        wayBillService.setWaybillStatusList(list,waybillStatusEnum);
    }

    @Override
    public void saveTaskWaybillBatch(List<TaskWaybillDTO> list) {
        taskWayBillFeign.saveBatch(list);
    }

    @Override
    public List<TaskWaybillDTO> getFreightListByTaskId(Long taskId) {
        return taskWayBillFeign.getFreightListByTaskId(taskId);
    }

    @Override
    public AmapGeoCodeResult geoCode(String address) {
        return transportFeign.geoCode(address);
    }

    @Override
    public List<WayBillDTO> getBatch(List<Long> waybillIdList) {
        return wayBillService.getBatch(waybillIdList);
    }
}
