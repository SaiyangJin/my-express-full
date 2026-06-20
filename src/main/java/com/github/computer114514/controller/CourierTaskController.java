package com.github.computer114514.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.domian.entity.CourierTaskEntity;
import com.github.computer114514.dto.courier.CourierLoginDTO;
import com.github.computer114514.service.CourierTaskService;
import com.github.computer114514.vo.courier.CourierBaseLoginVO;
import com.github.computer114514.vo.courier.CourierTaskVO;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/courier/task")
public class CourierTaskController {
    @Resource
    private CourierTaskService courierTaskService;

    @GetMapping("/getUnPicked/{id}/{type}")
    public ResponseEntity<BasePageVO<CourierTaskVO>> getUnPicked(@PathVariable("id") @Nonnull Long id,@PathVariable("type")  Integer type){
        return courierTaskService.getUnPicked(id,type);
    }

}
