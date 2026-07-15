package com.github.computer114514.web.manager.controller.driver;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.web.manager.service.driver.DriverWebService;
import com.github.computer114514.web.manager.vo.courier.CourierVO;
import com.github.computer114514.web.manager.vo.driver.DriverCreateVO;
import com.github.computer114514.web.manager.vo.driver.DriverUpdateVO;
import com.github.computer114514.web.manager.vo.driver.DriverVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manager/driver")
@Validated
public class DriverController {
    @Resource
    private DriverWebService driverWebService;
    @GetMapping("/getPage")
    public ResponseEntity<BasePageVO<DriverVO>> getPage(@Valid BasePageRequestDTO basePageRequestDTO){
        BasePageVO<DriverVO> courierList = driverWebService.getCourierList(basePageRequestDTO);
        return ResponseEntity.success(courierList);
    }
    @PostMapping("/create")
    public ResponseEntity<Void> create(@RequestBody @Valid DriverCreateVO driverCreateVO){

        driverWebService.create(driverCreateVO);
        return ResponseEntity.success();
    }
    @PostMapping("/update")
    public ResponseEntity<Void> update(@RequestBody @Valid DriverUpdateVO driverUpdateVO){
        driverWebService.updateCourier(driverUpdateVO);
        return ResponseEntity.success();
    }
    @PostMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") @NotNull(message = "id不能为空") Long id){
        driverWebService.delete(id);
        //创造先判空
        return ResponseEntity.success();
    }
}
