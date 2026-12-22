package com.github.computer114514.driver.service.controller;

import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.driver.domain.dto.DriverDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskArriveDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskStartTransportDTO;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.driver.service.service.TransportTaskFlowService;
import com.github.computer114514.driver.service.service.TransportTaskService;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // ⭐ 必须加，且不要在这里写路径！
@RequestMapping("/driver") // ⭐ URL 路径写在这里
@Validated // ⭐ 触发简单参数的校验
public class TransportTaskController {
    @Resource
    private TransportTaskService transportTaskService;
    @Resource
    private TransportTaskFlowService transportTaskFlowService;
    // ==================== 运输任务相关 ====================

    @PostMapping("/task/dispatch")
    public Long dispatchTransportTask(@RequestBody @Valid TransportTaskDTO transportTaskDTO) {
        return transportTaskService.dispatchTransportTask(transportTaskDTO);
    }

    @GetMapping("/task/{taskId}")
    public TransportTaskDTO getById(@PathVariable("taskId") long taskId) {
        return transportTaskService.getById(taskId);
    }

    @GetMapping("/task/has")
    public boolean hasTask(@RequestParam("taskId") long taskId) {
        return transportTaskService.hasTask(taskId);
    }

    @GetMapping("/task/page")
    public BasePageDTO<TransportTaskDTO> getPage(
            @RequestParam("pageNum") @NotNull(message = "页码不能为空") Integer pageNum,
            @RequestParam("pageSize") @NotNull(message = "每页数量不能为空") Integer pageSize,
            @RequestParam("type") @NotNull(message = "查询类型不能为空") DriverQueryTypeEnum driverQueryTypeEnum) {
        return transportTaskService.getPage(pageNum, pageSize, driverQueryTypeEnum);
    }

    @GetMapping("/task/detail/{taskId}")
    public TransportTaskDTO getTransportTaskDetail(
            @PathVariable("taskId") @NotNull(message = "任务ID不能为空") Long taskId) {
        return transportTaskService.getTransportTaskDetail(taskId);
    }

    @PostMapping("/task/start")
    public void startTransport(@RequestBody @Valid TransportTaskStartTransportDTO transportTaskStartTransportDTO) {
        transportTaskFlowService.startTransport(transportTaskStartTransportDTO);
    }

    @PostMapping("/task/arrive")
    public void arrive(@RequestBody @Valid TransportTaskArriveDTO transportTaskArriveDTO) {
        transportTaskService.arrive(transportTaskArriveDTO);
    }

    @PostMapping("/task/comeback")
    public void comeBackRegistry(@RequestParam("taskId") @NotNull(message = "任务ID不能为空") Long taskId) {
        transportTaskFlowService.comeBackRegistry(taskId);
    }
    @DeleteMapping("/task/remove")
    void removeTask(@RequestParam("taskId") Long taskId){
        transportTaskService.removeTask(taskId);
    }

}
