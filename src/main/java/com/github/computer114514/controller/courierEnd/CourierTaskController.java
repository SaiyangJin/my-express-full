package com.github.computer114514.controller.courierEnd;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.enums.courierEnd.CourierTaskQueryTypeEnum;
import com.github.computer114514.service.CourierTaskService;
import com.github.computer114514.vo.courierEnd.CourierTaskVO;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;



@RestController
@RequestMapping("/courier/task")
@Validated
public class CourierTaskController {
    @Resource
    private CourierTaskService courierTaskService;

    @GetMapping("/getUnPicked/{id}/{type}")
    public ResponseEntity<BasePageVO<CourierTaskVO>> getUnPicked(@PathVariable("id") @NotNull(message="id不能为空") Long id,
                                                                 @NotNull(message="类型不能为空") @PathVariable("type") Integer type){
        BasePageVO<CourierTaskVO> basePageVO=courierTaskService.getUnPicked(id,type);
        return ResponseEntity.success(basePageVO);
    }

}
