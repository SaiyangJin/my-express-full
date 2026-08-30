package com.github.computer114514.courier.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.courier.service.CourierTaskService;
import com.github.computer114514.courier.vo.CourierTaskSimpleVO;
import com.github.computer114514.courier.vo.CourierTaskVO;
import com.github.computer114514.courier.vo.DispatchVO;
import com.github.computer114514.courier.vo.PickUpVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/courier/task")
@Validated
public class CourierTaskController {
    @Resource
    private CourierTaskService courierTaskService;

    @GetMapping("/getUnPicked/{type}/{taskType}")
    public ResponseEntity<BasePageVO<CourierTaskSimpleVO>> getUnPicked(
            @NotNull(message="类型不能为空") @PathVariable("type") Integer type,
            @NotNull(message="类型不能为空") @PathVariable("taskType") Integer taskType){
        BasePageVO<CourierTaskSimpleVO> basePageVO=courierTaskService.getUnPicked(type,taskType);
        return ResponseEntity.success(basePageVO);
    }
    @GetMapping("/getTaskDetail/{id}")
    public ResponseEntity<CourierTaskVO> getTaskDetail(@NotNull(message="任务id不能为空!") @PathVariable("id") Long id){
        CourierTaskVO courierTaskVO=courierTaskService.getTaskDetail(id);
        return ResponseEntity.success(courierTaskVO);
    }
    @PostMapping("/pickUp")
    public ResponseEntity<Void> pickUp(@Valid @RequestBody PickUpVO pickUpVO){
        courierTaskService.pickUp(pickUpVO);
//        return ResponseEntity.success(courierTaskVO);
        return ResponseEntity.success();
    }
    @PostMapping("/dispatch")
    public ResponseEntity<Void> dispatch(@Valid @RequestBody DispatchVO dispatchVO){
        courierTaskService.dispatch(dispatchVO);
//        return ResponseEntity.success(courierTaskVO);
        return ResponseEntity.success();
    }

}
