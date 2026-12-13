package com.github.computer114514.base.service.controller;

import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.service.service.TruckService;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/base/truck")
@Validated // 触发简单参数的校验
public class TruckController {

    @Resource
    private TruckService truckService;

    @PostMapping("/create")
    void createTruck(@RequestBody @Valid TruckDTO truckDTO) {
        truckService.createTruck(truckDTO);
    }

    @PostMapping("/update")
    void updateTruck(@RequestBody @Valid TruckDTO truckDTO) {
        truckService.updateTruck(truckDTO);
    }

    // 分页查询用 POST，因为 BasePageRequestDTO 可能字段很多，放 URL 不合适
    @PostMapping("/page")
    BasePageDTO<TruckDTO> getTruck(@RequestBody BasePageRequestDTO basePageRequestDTO) {
        return truckService.getTruck(basePageRequestDTO);
    }

    @DeleteMapping("/{id}")
    void deleteTruck(@PathVariable("id") @NotNull(message = "id不能为空") Long id) {
        truckService.deleteTruck(id);
    }

    @GetMapping("/{truckId}")
    TruckDTO getByTruckId(@PathVariable("truckId") @NotNull(message = "truckId不能为空") Long truckId) {
        return truckService.getByTruckId(truckId);
    }

    @GetMapping("/undispatched/{organId}")
    TruckDTO getUnDispatchedTruck(@PathVariable("organId") @NotNull(message = "organId不能为空") Long organId) {
        return truckService.getUnDispatchedTruck(organId);
    }

    @PostMapping("/{truckId}/bind/{courierId}")
    void bindCourier2Truck(@PathVariable("truckId") @NotNull(message = "truckId不能为空") Long truckId,
                           @PathVariable("courierId") @NotNull(message = "courierId不能为空") Long courierId) {
        truckService.bindCourier2Truck(truckId, courierId);
    }

    @PostMapping("/{truckId}/status")
    void setTruckStatus(@PathVariable("truckId") @NotNull(message = "truckId不能为空") Long truckId,
                        @RequestParam("status") @NotNull(message = "状态不能为空") TruckStatusEnum truckStatusEnum) {
        truckService.setTruckStatus(truckId, truckStatusEnum);
    }
}