package com.github.computer114514.transport.service.controller;

import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.transport.domain.dto.AmapGeoCodeResult;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import com.github.computer114514.transport.service.service.MapService;
import com.github.computer114514.transport.service.service.RouteService;
import com.github.computer114514.transport.service.service.TaskWayBillService;
import com.github.computer114514.transport.service.service.TransportService;
import com.github.computer114514.transport.service.service.WayBillFlowService;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/transport")
@Validated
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
    private WayBillFlowService wayBillFlowService;

    @Resource
    private TaskWayBillService taskWayBillService;


    @PostMapping("/generate")
    public void generateRouteAndWaybill(@RequestBody @Valid RouteDTO routeDTO) {
        transportService.generateRouteAndWaybill(routeDTO);
    }

    // ==================== 运单管理相关 ====================

    @GetMapping("/waybill/{waybillId}")
    public WayBillDTO getWayBillById(
            @PathVariable("waybillId") @NotNull(message = "运单ID不能为空") Long waybillId) {
        return wayBillService.getWaybillById(waybillId);
    }

    @GetMapping("/waybill/has")
    public boolean has(@RequestParam("waybillId") long waybillId) {
        return wayBillService.has(waybillId);
    }

    @PutMapping("/waybill/arrive")
    public void waybillOnArriveList(
            @RequestBody @NotEmpty(message = "运单ID列表不能为空") List<Long> waybillIdList,
            @RequestParam("organId") @NotNull(message = "机构ID不能为空") Long organId) {

        wayBillService.onArriveList(waybillIdList, organId);
    }

    @PutMapping("/waybill/status")
    public void setWaybillStatusList(
            @RequestBody @NotEmpty(message = "运单ID列表不能为空") List<Long> list,
            @RequestParam("status") @NotNull(message = "运单状态不能为空") WaybillStatusEnum waybillStatusEnum) {
        wayBillFlowService.setWaybillStatusList(list, waybillStatusEnum);
    }

    // ==================== 任务运单关联相关 ====================

    @PostMapping("/task-waybill/batch")
    public void saveTaskWaybillBatch(@RequestBody @NotEmpty(message = "任务运单列表不能为空") List<TaskWaybillDTO> list) {
        taskWayBillService.saveBatch(list);
    }

    @GetMapping("/task-waybill/{taskId}")
    public List<TaskWaybillDTO> getFreightListByTaskId(
            @PathVariable("taskId") @NotNull(message = "任务ID不能为空") Long taskId) {
        return taskWayBillService.getFreightListByTaskId(taskId);
    }

    // ==================== 地图服务相关 ====================

    @GetMapping("/geocode")
    public AmapGeoCodeResult geoCode(
            @RequestParam("address") @NotBlank(message = "地址不能为空") String address) {
        return mapService.geoCode(address);
    }

    @GetMapping("/getRoute")
    public RouteDTO getRoute(@RequestParam("orderId") @NotBlank(message = "订单Id不能为空") String orderId) {
        return routeService.getRouteByOrderId(orderId);
    }

    @GetMapping("/map/driverRoutePlan")
    public List<CoordinateDTO> driverRoutePlan(
            @RequestParam("list") @NotEmpty(message = "途径坐标不能为空！") List<CoordinateDTO> list) {
        return mapService.driverRoutePlan(list);
    }

    @GetMapping("/getWaybillList/{taskId}")
    List<WayBillDTO> getWaybillListByTaskId(@PathVariable Long taskId) {
        return wayBillService.getWayBillListByTaskId(taskId);
    }

    @GetMapping("/waybill/order-id/{orderId}")
    WayBillDTO getWaybillByOrderId(@PathVariable("orderId") @NotNull(message = "请输入订单Id！") String orderId) {
        return wayBillService.getWaybillByOrderId(orderId);
    }

    @GetMapping("/getWaybillBatch")
    List<WayBillDTO> getBatch(@RequestParam("waybillIdList") List<Long> waybillIdList) {
        return wayBillService.getBatch(waybillIdList);
    }

    @DeleteMapping("/task-waybill/delete")
    void removeTaskWaybillByTaskId(@RequestParam("taskId") Long taskId) {
        taskWayBillService.removeTaskWaybillByTaskId(taskId);
    }
}
