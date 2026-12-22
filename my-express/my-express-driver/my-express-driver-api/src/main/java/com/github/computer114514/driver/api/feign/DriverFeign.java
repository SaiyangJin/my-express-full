package com.github.computer114514.driver.api.feign;

import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.driver.domain.dto.*;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "driver-service")
public interface DriverFeign {

    // ==================== 司机管理相关 ====================

    @PostMapping("/driver")
    void create(@RequestBody DriverCreateDTO driverCreateDTO);

    @PutMapping("/driver")
    void update(@RequestBody DriverUpdateDTO driverUpdateDTO);

    @DeleteMapping("/driver/{id}")
    void delete(@PathVariable("id") Long id);

    @PostMapping("/driver/list")
    BasePageDTO<DriverDTO> getList(@RequestBody BasePageRequestDTO basePageRequestDTO);

    // ==================== 司机登录相关 ====================

    @GetMapping("/driver/captcha")
    String getCaptcha(@RequestParam("sign") String sign);

    @PostMapping("/driver/login")
    BaseLoginVO<DriverBaseInfoDTO> login(@RequestBody DriverLoginRequestDTO driverLoginRequestDTO);

    // ==================== 司机状态相关 ====================

    @GetMapping("/driver/relax")
    DriverDTO getRelaxDriver();

    @GetMapping("/driver/relax/list")
    List<Long> getRelaxDriverList(@RequestParam("organId") Long organId);

    @PostMapping("/driver/status")
    void setDriverStatus(
            @RequestParam("driverId") Long driverId,
            @RequestParam("driverStatusEnum") DriverStatusEnum driverStatusEnum);

    // ==================== 运输任务相关 ====================

    @PostMapping("/driver/task/dispatch")
    Long dispatchTransportTask(@RequestBody TransportTaskDTO transportTaskDTO);

    @GetMapping("/driver/task/{taskId}")
    TransportTaskDTO getById(@PathVariable("taskId") long taskId);

    @GetMapping("/driver/task/has")
    boolean hasTask(@RequestParam("taskId") long taskId);

    @GetMapping("/driver/task/page")
    BasePageDTO<TransportTaskDTO> getPage(
            @RequestParam("pageNum") Integer pageNum,
            @RequestParam("pageSize") Integer pageSize,
            @RequestParam("type") DriverQueryTypeEnum driverQueryTypeEnum);

    @GetMapping("/driver/task/detail/{taskId}")
    TransportTaskDTO getTransportTaskDetail(@PathVariable("taskId") Long taskId);

    @PostMapping("/driver/task/start")
    void startTransport(@RequestBody TransportTaskStartTransportDTO transportTaskStartTransportDTO);

    @PostMapping("/driver/task/arrive")
    void arrive(@RequestBody TransportTaskArriveDTO transportTaskArriveDTO);

    @PostMapping("/driver/task/comeback")
    void comeBackRegistry(@RequestParam("taskId") Long taskId);

    @GetMapping("/driver/relax/one")
    Long getRelaxestDriver(@RequestParam("startOrganId") Long startOrganId);

    @DeleteMapping("/driver/task/remove")
    void removeTask(@RequestParam("taskId") Long taskId);

    @GetMapping("/driver/{driverId}")
    DriverDTO getDriverById(@PathVariable Long driverId);
}