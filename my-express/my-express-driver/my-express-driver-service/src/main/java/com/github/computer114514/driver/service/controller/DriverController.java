package com.github.computer114514.driver.service.controller;

import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.driver.domain.dto.*;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.driver.service.service.DriverService;
import com.github.computer114514.driver.service.service.TransportTaskService;
import com.github.computer114514.transport.domain.dto.FreightDTO;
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
    public BasePageDTO<DriverDTO> getList(@RequestBody @Valid BasePageRequestDTO basePageRequestDTO) {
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



    @GetMapping("/relax/list")
    public List<Long> getRelaxDriverList(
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
    @GetMapping("/relax/one")
    Long getRelaxestDriver(@RequestParam("startOrganId") Long startOrganId){
        return driverService.getRelaxestDriver(startOrganId);
    };

    @GetMapping("/{driverId}")
    DriverDTO getDriverById(@PathVariable Long driverId){
        return driverService.getDriverById(driverId);
    }

}