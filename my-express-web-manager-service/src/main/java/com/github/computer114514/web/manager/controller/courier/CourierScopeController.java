package com.github.computer114514.web.manager.controller.courier;

import com.github.computer114514.common.entity.ResponseEntity;

import com.github.computer114514.web.manager.service.courier.CourierScopeService;
import com.github.computer114514.web.manager.vo.mongo.CourierScopeSaveVO;
import com.github.computer114514.web.manager.vo.mongo.CourierScopeVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manager/courierScope")
@Validated
public class CourierScopeController {
    @Resource
    private CourierScopeService courierScopeService;

    @PostMapping("/save")
    public ResponseEntity<Void> save(@RequestBody @Valid CourierScopeSaveVO courierScopeSaveVO){
        courierScopeService.save(courierScopeSaveVO);
        return ResponseEntity.success();
    }
    @GetMapping("/{id}")
    public ResponseEntity<CourierScopeVO> get(@PathVariable @NotNull(message = "id不能为空")  Long id){
        CourierScopeVO courierScopeVO =courierScopeService.getByCourierId(id);
        return ResponseEntity.success(courierScopeVO);
    }
    @PostMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable @NotNull(message = "id不能为空") Long id){
        courierScopeService.deleteByCourierID(id);
        return ResponseEntity.success();
    }

}
