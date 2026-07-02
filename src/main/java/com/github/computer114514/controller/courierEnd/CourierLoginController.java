package com.github.computer114514.controller.courierEnd;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.dto.courier.CourierLoginDTO;
import com.github.computer114514.service.CourierService;
import com.github.computer114514.vo.courierEnd.CourierBaseLoginVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;


@RestController
@RequestMapping("/courier")
public class CourierLoginController {
    @Resource
    private CourierService courierService;

    @PostMapping("/login")
    public ResponseEntity<CourierBaseLoginVO> login(@RequestBody @Valid CourierLoginDTO courierLoginDTO){
        CourierBaseLoginVO courierBaseLoginVO = courierService.login(courierLoginDTO);
        return ResponseEntity.success(courierBaseLoginVO);
    }
}
