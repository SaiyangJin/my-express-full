package com.github.computer114514.oms.service.controller;

import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.oms.domain.dto.*;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import com.github.computer114514.oms.service.service.OrderService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // ⭐ 必须加！否则不会返回 JSON
@RequestMapping("/order")
@Validated // ⭐ 触发简单参数的校验
public class OrderController {

    @Resource
    private OrderService orderService;

    @PostMapping
    public void save(@RequestBody @Valid MailingSaveDTO mailingSaveDTO) {
        orderService.orderSave(mailingSaveDTO);
    }

    @PutMapping("/status")
    public void setOrderStatus(
            @RequestParam("orderId") @NotBlank(message = "订单ID不能为空") String orderId,
            @RequestParam("status") @NotNull(message = "订单状态不能为空") OrderStatusEnum orderStatusEnum) {
        orderService.setOrderStatus(orderId, orderStatusEnum);
    }

    @GetMapping("/{orderId}")
    public OrderDTO getByOrderId(
            @PathVariable("orderId") @NotBlank(message = "订单ID不能为空") String orderId) {
        return orderService.getByOrderId(orderId);
    }

    @PostMapping("/pickup")
    public void onPickUp(
            @RequestParam("orderId") @NotBlank(message = "订单ID不能为空") String orderId,
            @RequestParam("weight") @NotNull(message = "请输入物品总重量") @Min(value = 1, message = "重量必须大于0") Integer weight,
            @RequestParam("volume") @NotNull(message = "请输入物品总体积") @Min(value = 1, message = "体积必须大于0") Integer volume) {
        orderService.onPickUp(orderId, weight, volume);
    }

    @PutMapping("/status/list")
    public void setOrderStatusList(
            @RequestBody @NotEmpty(message = "订单ID列表不能为空") List<String> orderIds, // ⭐ 修正命名
            @RequestParam("status") @NotNull(message = "订单状态不能为空") OrderStatusEnum orderStatusEnum) {
        orderService.setOrderStatusList(orderIds, orderStatusEnum);
    }

    @PostMapping("/price")
    public Integer getPrice(@RequestBody @Valid GetPriceDTO getPriceDTO) {
        return orderService.getPrice(getPriceDTO);
    }

    @GetMapping("/getPage")
    public BasePageVO<OrderDTO> getPage(@RequestParam("type")
                                            @Valid     @NotNull(message = "请选择类型!")
                                            @Schema(description = "查询类型: 1-待寄出, 2-已寄出, 3-已取消")
                                            OrderQueryTypeEnum type,@Valid OrderQueryRequestDTO orderQueryRequestDTO) {
        return orderService.getPage(type,orderQueryRequestDTO);
    }

    @GetMapping("/getDetail/{id}")
    OrderDTO getDetail(@PathVariable("id") @NotNull(message = "请选择订单") @Parameter(required = true) String orderId){
        return orderService.getDetail(orderId);
    };
    @PostMapping("/cancelOrder/{id}")
    CancelOrderDTO cancelOrder(@PathVariable("id") @NotNull(message = "请选择订单") @Parameter(required = true) String orderId){
        return orderService.cancelOrder(orderId);
    }

    @GetMapping("/getByOrderIds")
    List<OrderDTO> getBatch(@RequestParam List<String> orderIdList){
        return orderService.getBatch(orderIdList);
    }

}