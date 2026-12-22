package com.github.computer114514.transport.api;

import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.transport.domain.dto.*;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "transport-service") // ⭐ 替换成你实际注册在 Nacos 上的服务名
public interface TransportFeign {

    // ==================== 路线规划相关 ====================

    /**
     * 规划路线并生成运单
     */
    @PostMapping("/transport/generate")
    void generate(@RequestBody RouteDTO routeDTO);

    // ==================== 运单管理相关 ====================

    @GetMapping("/transport/waybill/{waybillId}")
    WayBillDTO getWayBillById(@PathVariable("waybillId") Long waybillId);

    @GetMapping("/transport/waybill/has")
    boolean has(@RequestParam("waybillId") long waybillId);

    /**
     * 到达改变运单状态（批量）
     */
    @PutMapping("/transport/waybill/arrive")
    void waybillOnArriveList(
            @RequestBody List<Long> waybillIdList,
            @RequestParam("organId") Long organId);

    /**
     * 批量设置运单状态
     */
    @PutMapping("/transport/waybill/status")
    void setWaybillStatusList(
            @RequestBody List<Long> list,
            @RequestParam("status") WaybillStatusEnum waybillStatusEnum);

    // ==================== 任务运单关联相关 ====================

    @PostMapping("/transport/task-waybill/batch")
    void saveTaskWaybillBatch(@RequestBody List<TaskWaybillDTO> list);

    @GetMapping("/transport/task-waybill/{taskId}")
    List<TaskWaybillDTO> getFreightListByTaskId(@PathVariable Long taskId);

    /**
     * 多表联查方法，传入一个taskId，返回taskId对应的运单详情
     */
    @GetMapping("/transport/getWaybillList/{taskId}")
    List<WayBillDTO> getWaybillListByTaskId(@PathVariable Long taskId);

    // ==================== 地图服务相关 ====================

    @GetMapping("/transport/geocode")
    AmapGeoCodeResult geoCode(@RequestParam("address") String address);

    /**
     * 依据单号查询路线，需要正常的路线哦
     * @param orderId
     * @return
     */
    @GetMapping("/transport/getRoute")
    RouteDTO getRouteByOrderId(@RequestParam("orderId") String orderId);

    @GetMapping("/transport/map/driverRoutePlan")
     List<CoordinateDTO> driverRoutePlan(@RequestParam("list") List<CoordinateDTO> list);

    @GetMapping("/transport/waybill/order-id/{orderId}")
    WayBillDTO getWaybillByOrderId(@PathVariable("orderId") String orderId);

    //这时候，输入
    @GetMapping("/transport/getWaybillBatch")
    List<WayBillDTO> getBatch(@RequestParam("waybillIdList") List<Long> waybillIdLIst);

    @DeleteMapping("/transport/task-waybill/delete")
    void removeTaskWaybillByTaskId(@RequestParam("taskId") Long taskId);


}