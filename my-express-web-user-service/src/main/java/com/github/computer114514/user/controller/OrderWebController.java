package com.github.computer114514.user.controller;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.user.service.OrderService;
import com.github.computer114514.user.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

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
    public ResponseEntity<List<OrderSimpleVO>> getPage(@NotNull(message = "请选择类型!")
                      @Parameter(description = "查询类型: 1-待寄出, 2-已寄出, 3-已取消", required = true)
                    @RequestParam("type") OrderQueryTypeEnum type,
                    @RequestParam("pageNum") @NotNull(message = "页码不能为空")
                    @Parameter(description = "第几页", required = true)
                    Integer pageNum,
                    @RequestParam("pageSize") @NotNull(message = "每页数量不能为空")
                    @Parameter(description = "分页大小", required = true)
                                                           Integer pageSize){
        return ResponseEntity.success(orderService.getPage(type));
    }

    @GetMapping("/getDetail/{id}")
    @Operation(summary = "查看订单细节")
    public ResponseEntity<OrderDetailVO> getDetail(
            @PathVariable("id") @NotNull(message = "请选择订单") @Parameter(required = true) String orderId){
        return ResponseEntity.success(orderService.getDeatil(orderId));
    }

    @PostMapping("/cancelOrder/{id}")
    @Operation(summary = "取消订单")
    public CancelOrderVO cancelOrder(
            @PathVariable("id") @NotNull(message = "请选择订单") @Parameter(required = true) String orderId){
        return orderService.cancelOrder(orderId);
    }

}
