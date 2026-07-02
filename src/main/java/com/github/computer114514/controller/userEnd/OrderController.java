package com.github.computer114514.controller.userEnd;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.dto.MailingSaveDTO;
import com.github.computer114514.service.OrderService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
public class OrderController {
    @Resource
    private OrderService orderService;

    @PostMapping("/mallingSave")
    public ResponseEntity<Void> mailingSave(@RequestBody @Valid MailingSaveDTO mailingSaveDTO){
        orderService.mailingSave(mailingSaveDTO);
        return ResponseEntity.success();
    }
}
