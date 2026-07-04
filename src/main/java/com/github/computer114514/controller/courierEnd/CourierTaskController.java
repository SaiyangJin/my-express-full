package com.github.computer114514.controller.courierEnd;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.dto.courier.PickUpDTO;
import com.github.computer114514.enums.courierEnd.CourierTaskQueryTypeEnum;
import com.github.computer114514.service.CourierTaskService;
import com.github.computer114514.vo.courierEnd.CourierTaskSimpleVO;
import com.github.computer114514.vo.courierEnd.CourierTaskVO;
import jakarta.annotation.Nonnull;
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

    @GetMapping("/getUnPicked/{type}")
    public ResponseEntity<BasePageVO<CourierTaskSimpleVO>> getUnPicked(@NotNull(message="类型不能为空") @PathVariable("type") Integer type){
        BasePageVO<CourierTaskSimpleVO> basePageVO=courierTaskService.getUnPicked(type);
        return ResponseEntity.success(basePageVO);
    }
    @GetMapping("/getTaskDetail/{id}")
    public ResponseEntity<CourierTaskVO> getTaskDetail(@NotNull(message="任务id不能为空!") @PathVariable("id") Long id){
        CourierTaskVO courierTaskVO=courierTaskService.getTaskDetail(id);
        return ResponseEntity.success(courierTaskVO);
    }
    @PostMapping("/pickUp")
    public ResponseEntity<Void> pickUp(@Valid @RequestBody PickUpDTO pickUpDTO){
        courierTaskService.pickUp(pickUpDTO);
//        return ResponseEntity.success(courierTaskVO);
        return ResponseEntity.success();
    }

}
