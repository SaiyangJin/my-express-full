package com.github.computer114514.courier.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.courier.service.CourierService;
import com.github.computer114514.courier.vo.CourierBaseLoginVO;
import com.github.computer114514.courier.vo.CourierLoginRequestVO;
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
    public ResponseEntity<CourierBaseLoginVO> login(@RequestBody @Valid CourierLoginRequestVO courierLoginRequestVO){
        CourierBaseLoginVO courierBaseLoginVO = courierService.login(courierLoginRequestVO);
        return ResponseEntity.success(courierBaseLoginVO);
    }
}
