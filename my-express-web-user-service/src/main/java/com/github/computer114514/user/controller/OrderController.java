package com.github.computer114514.user.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.user.service.OrderService;
import com.github.computer114514.user.vo.MailingSaveVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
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
    @Transactional
    public ResponseEntity<Void> mailingSave(@RequestBody @Valid MailingSaveVO mailingSaveVO){
        orderService.mailingSave(mailingSaveVO);
        return ResponseEntity.success();
    }
}
