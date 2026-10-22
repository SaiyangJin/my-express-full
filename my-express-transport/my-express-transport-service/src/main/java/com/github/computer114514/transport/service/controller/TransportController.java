package com.github.computer114514.transport.service.controller;

import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.transport.domain.dto.AmapGeoCodeResult;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import com.github.computer114514.transport.service.service.*;
import com.github.computer114514.transport.service.service.impl.TaskWaybillImpl;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // ⭐ 必须加
@RequestMapping("/transport")
@Validated // ⭐ 触发简单参数的校验
public class TransportController {

    @Resource
    private TransportService transportService;

    @Resource
    private MapService mapService;
    @Resource
    private RouteService routeService;
    @Resource
    private WayBillService wayBillService;
    @Resource
    private TaskWayBillService taskWayBillService;

    // ==================== 路线规划相关 ====================

    @PostMapping("/route")
    public void create(@RequestBody @Valid RouteDTO routeDTO) {
        transportService.create(routeDTO);
    }

    // ==================== 运单管理相关 ====================

    @GetMapping("/waybill/{waybillId}")
    public WayBillDTO getWayBillById(
            @PathVariable("waybillId") @NotNull(message = "运单ID不能为空") Long waybillId) {
        return transportService.getWayBillById(waybillId);
    }

    @GetMapping("/waybill/has")
    public boolean has(@RequestParam("waybillId") long waybillId) {
        return transportService.has(waybillId);
    }

    @PutMapping("/waybill/arrive")
    public void waybillOnArriveList(
            @RequestBody @NotEmpty(message = "运单ID列表不能为空") List<Long> waybillIdList,
            @RequestParam("organId") @NotNull(message = "机构ID不能为空") Long organId) {
        transportService.waybillOnArriveList(waybillIdList, organId);
    }

    @PutMapping("/waybill/status")
    public void setWaybillStatusList(
            @RequestBody @NotEmpty(message = "运单ID列表不能为空") List<Long> list,
            @RequestParam("status") @NotNull(message = "运单状态不能为空") WaybillStatusEnum waybillStatusEnum) {
        transportService.setWaybillStatusList(list, waybillStatusEnum);
    }

    // ==================== 任务运单关联相关 ====================

    @PostMapping("/task-waybill/batch")
    public void saveTaskWaybillBatch(@RequestBody @NotEmpty(message = "任务运单列表不能为空") List<TaskWaybillDTO> list) {
        transportService.saveTaskWaybillBatch(list);
    }

    @GetMapping("/task-waybill/{taskId}")
    public List<TaskWaybillDTO> getFreightListByTaskId(
            @PathVariable("taskId") @NotNull(message = "任务ID不能为空") Long taskId) {
        return transportService.getFreightListByTaskId(taskId);
    }

    // ==================== 地图服务相关 ====================

    @GetMapping("/geocode")
    public AmapGeoCodeResult geoCode(
            @RequestParam("address") @NotBlank(message = "地址不能为空") String address) {
        return mapService.geoCode(address); // ⭐ 注意这里调用的是 mapService
    }

    @GetMapping("/getRoute")
    public RouteDTO getRoute(@RequestParam("orderId") @NotBlank(message = "订单Id不能为空") String orderId) {
        return routeService.getRouteByOrderId(orderId); // ⭐ 注意这里调用的是 mapService
    }

    @GetMapping("/map/driverRoutePlan")
    public List<CoordinateDTO> driverRoutePlan(
            @RequestParam("list") @NotEmpty(message = "途径坐标不能为空！") List<CoordinateDTO> list) {
        return mapService.driverRoutePlan(list); // ⭐ 注意这里调用的是 mapService
    }

    @GetMapping("/waybill/order-id/{orderId}")
    WayBillDTO getWaybillByOrderId(@PathVariable("orderId") @NotNull(message="请输入订单Id！") String orderId){
        return wayBillService.getWaybillByOrderId(orderId);
    };

    @GetMapping("/getWaybillBatch")
    List<WayBillDTO> getBatch(@RequestParam("waybillIdList") List<Long> waybillIdList) {
        return transportService.getBatch(waybillIdList);
    }

    @DeleteMapping("/transport/task-waybill/delete")
    void removeTaskWaybillByTaskId(@RequestParam("taskId") Long taskId){
        taskWayBillService.removeTaskWaybillByTaskId(taskId);
    }
}