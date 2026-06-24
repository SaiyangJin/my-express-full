package com.github.computer114514.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.dto.courier.CourierLoginDTO;
import com.github.computer114514.service.CourierService;
import com.github.computer114514.vo.courierEnd.CourierBaseLoginVO;
import jakarta.annotation.Resource;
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
    public ResponseEntity<CourierBaseLoginVO> login(@RequestBody CourierLoginDTO courierLoginDTO){
        return courierService.login(courierLoginDTO);
    }
}
