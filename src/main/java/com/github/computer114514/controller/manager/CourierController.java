package com.github.computer114514.controller.manager;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.service.CourierService;
import com.github.computer114514.vo.manager.courier.CourierVO;
import jakarta.annotation.Resource;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/courier")
public class CourierController {


    @GetMapping("/getCourierPage")
    public ResponseEntity<BasePageVO<CourierVO>> getPage(){

    }
}
