package com.github.computer114514.web.manager.controller.truck;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.web.manager.service.TruckWebService;
import com.github.computer114514.web.manager.vo.driver.DriverCreateVO;
import com.github.computer114514.web.manager.vo.driver.DriverUpdateVO;
import com.github.computer114514.web.manager.vo.driver.DriverVO;
import com.github.computer114514.web.manager.vo.truck.TruckCreateVO;
import com.github.computer114514.web.manager.vo.truck.TruckUpdateVO;
import com.github.computer114514.web.manager.vo.truck.TruckVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manager/truck")
@Validated
public class TruckController {
    @Resource
    private TruckWebService truckWebService;
    @GetMapping("/getPage")
    public ResponseEntity<BasePageVO<TruckVO>> getPage(@Valid BasePageRequestDTO basePageRequestDTO){
        BasePageVO<TruckVO> courierList = truckWebService.getTruckPage(basePageRequestDTO);
        return ResponseEntity.success(courierList);
    }
    @PostMapping("/create")
    public ResponseEntity<Void> create(@RequestBody @Valid TruckCreateVO truckCreateVO){
        truckWebService.create(truckCreateVO);
        return ResponseEntity.success();
    }
    @PostMapping("/update")
    public ResponseEntity<Void> update(@RequestBody @Valid TruckUpdateVO truckUpdateVO){
        truckWebService.updateCourier(truckUpdateVO);
        return ResponseEntity.success();
    }
    @PostMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") @NotNull(message = "id不能为空") Long id){
        truckWebService.delete(id);
        //创造先判空
        return ResponseEntity.success();
    }

    @PostMapping("/bind")
    public ResponseEntity<Void> bindCourierToTruck(
            @RequestParam("truckId") @NotNull(message="请选择卡车") Long truckId,
            @RequestParam("courierId") @NotNull(message="请选择司机") Long courierId){
        truckWebService.bindCourier2Truck(truckId,courierId);
        //创造先判空
        return ResponseEntity.success();
    }
}
