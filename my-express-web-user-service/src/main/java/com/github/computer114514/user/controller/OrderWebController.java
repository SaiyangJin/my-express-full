package com.github.computer114514.user.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.oms.domain.dto.OrderQueryRequestDTO;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.user.service.OrderService;
import com.github.computer114514.user.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/order")
@Tag(name = "用户端订单功能" ,description = "用户下订单，管理自己的订单")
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

    @GetMapping("/getPage")
    @Operation(summary = "获取自己的订单列表",description = "用户获取自己的订单列表")
    public ResponseEntity<BasePageVO<OrderSimpleVO>> getPage(@Valid     @NotNull(message = "请选择类型!")
                                                                 @Schema(description = "查询类型: 1-待寄出, 2-已寄出, 3-已取消")
                                                                 OrderQueryTypeEnum type, @ParameterObject  OrderQueryRequestDTO orderQueryRequestDTO){
        return ResponseEntity.success(orderService.getPage(type,orderQueryRequestDTO));
    }

    @GetMapping("/getDetail/{id}")
    @Operation(summary = "查看订单细节")
    public ResponseEntity<OrderDetailVO> getDetail(
            @PathVariable("id") @NotNull(message = "请选择订单") @Parameter(required = true) String orderId){
        return ResponseEntity.success(orderService.getDetail(orderId));
    }

    @PostMapping("/cancelOrder/{id}")
    @Operation(summary = "取消订单")
    public ResponseEntity<CancelOrderVO> cancelOrder(
            @PathVariable("id") @NotNull(message = "请选择订单") @Parameter(required = true) String orderId){
        return ResponseEntity.success(orderService.cancelOrder(orderId));
    }

    @GetMapping("/track")
    @Operation(summary = "查看物流")
    public ResponseEntity<TrackVO> getTrack(
            @RequestParam @NotNull(message = "请选择订单") @Parameter(required = true) String orderId){
        return ResponseEntity.success(orderService.getTrack(orderId));
    }
}
