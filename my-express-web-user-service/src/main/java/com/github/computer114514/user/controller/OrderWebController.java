package com.github.computer114514.user.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.user.service.OrderService;
import com.github.computer114514.user.vo.GetPriceVO;
import com.github.computer114514.user.vo.MailingSaveVO;
import com.github.computer114514.user.vo.PriceVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
public class OrderWebController {
    @Resource
    private OrderService orderService;

    @PostMapping("/mallingSave")
    @Transactional
    public ResponseEntity<Void> mailingSave(@RequestBody @Valid MailingSaveVO mailingSaveVO){
        orderService.mailingSave(mailingSaveVO);
        return ResponseEntity.success();
    }

    @PostMapping("/getPrice")
    public ResponseEntity<PriceVO> getPrice(@RequestBody @Valid GetPriceVO getPriceVO){
        PriceVO price=orderService.getPrice(getPriceVO);
        return ResponseEntity.success(price);
    }

}
