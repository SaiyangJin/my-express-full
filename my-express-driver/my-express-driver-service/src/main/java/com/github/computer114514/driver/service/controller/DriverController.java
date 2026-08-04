package com.github.computer114514.driver.service.controller;

import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.driver.domain.dto.*;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.driver.service.service.DriverService;
import com.github.computer114514.driver.service.service.TransportTaskService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // ⭐ 必须加，且不要在这里写路径！
@RequestMapping("/driver") // ⭐ URL 路径写在这里
@Validated // ⭐ 触发简单参数的校验
public class DriverController {

    @Resource
    private DriverService driverService;

    @Resource
    private TransportTaskService transportTaskService;

    // ==================== 司机管理相关 ====================

    @PostMapping
    public void create(@RequestBody @Valid DriverCreateDTO driverCreateDTO) {
        driverService.create(driverCreateDTO);
    }

    @PutMapping
    public void update(@RequestBody @Valid DriverUpdateDTO driverUpdateDTO) {
        driverService.update(driverUpdateDTO);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") @NotNull(message = "id不能为空") Long id) {
        driverService.delete(id);
    }

    @PostMapping("/list")
    public List<DriverDTO> getList(@RequestBody @Valid BasePageRequestDTO basePageRequestDTO) {
        return driverService.getList(basePageRequestDTO);
    }

    // ==================== 司机登录相关 ====================

    @GetMapping("/captcha")
    public String getCaptcha(@RequestParam("sign") String sign) {
        return driverService.getCaptcha(sign);
    }

    @PostMapping("/login")
    public BaseLoginVO<DriverBaseInfoDTO> login(@RequestBody @Valid DriverLoginRequestDTO driverLoginRequestDTO) {
        return driverService.login(driverLoginRequestDTO);
    }

    // ==================== 司机状态相关 ====================

    @GetMapping("/relax")
    public DriverDTO getRelaxDriver() {
        return driverService.getRelaxDriver();
    }

    @GetMapping("/relax/list")
    public List<DriverDTO> getRelaxDriverList(
            @RequestParam("organId") @NotNull(message = "机构ID不能为空") Long organId) {
        return driverService.getRelaxDriverList(organId);
    }

    @PostMapping("/status")
    @Transactional
    public void setDriverStatus(
            @RequestParam("driverId") @NotNull(message = "司机ID不能为空") Long driverId,
            @RequestParam("driverStatusEnum") @NotNull(message = "状态不能为空") DriverStatusEnum driverStatusEnum) {
        driverService.setDriverStatus(driverId, driverStatusEnum);
    }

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
        transportTaskService.startTransport(transportTaskStartTransportDTO);
    }

    @PostMapping("/task/arrive")
    public void arrive(@RequestBody @Valid TransportTaskArriveDTO transportTaskArriveDTO) {
        transportTaskService.arrive(transportTaskArriveDTO);
    }

    @PostMapping("/task/comeback")
    public void comeBackRegistry(@RequestParam("taskId") @NotNull(message = "任务ID不能为空") Long taskId) {
        transportTaskService.comeBackRegistry(taskId);
    }
}