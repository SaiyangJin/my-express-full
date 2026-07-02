package com.github.computer114514.controller.manager;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.dto.mongo.CourierScopeSaveDTO;
import com.github.computer114514.service.mongo.CourierScopeService;
import com.github.computer114514.vo.mongo.CourierScopeVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manager/courierScope")
@Validated
public class CourierScopeController {
    @Resource
    private CourierScopeService courierScopeService;

    @PostMapping("/save")
    public ResponseEntity<Void> save(@RequestBody @Valid CourierScopeSaveDTO courierScopeSaveDTO){
        courierScopeService.save(courierScopeSaveDTO);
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
