package com.github.computer114514.oms.api.feign;

import com.github.computer114514.oms.domain.dto.CancelOrderDTO;
import com.github.computer114514.oms.domain.dto.GetPriceDTO;
import com.github.computer114514.oms.domain.dto.MailingSaveDTO;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "oms-service")
public interface OrderFeign {

    @PostMapping("/order")
    void save(@RequestBody MailingSaveDTO mailingSaveDTO);

    @PutMapping("/order/status")
    void setOrderStatus(
            @RequestParam("orderId") String orderId,
            @RequestParam("status") OrderStatusEnum orderStatusEnum);

    @GetMapping("/order/{orderId}")
    OrderDTO getByOrderId(@PathVariable("orderId") String orderId);

    @PostMapping("/order/pickup")
    void onPickUp(
            @RequestParam("orderId") String orderId,
            @RequestParam("weight") Integer weight,
            @RequestParam("volume") Integer volume);

    @PutMapping("/order/status/list")
    void setOrderStatusList(
            @RequestBody List<String> orderIds, // ⭐ 修正：改为 List 并加 @RequestBody
            @RequestParam("status") OrderStatusEnum orderStatusEnum);

    @PostMapping("/order/price")
    Integer getPrice(@RequestBody GetPriceDTO getPriceDTO);

    @GetMapping("/order/getPage")
    List<OrderDTO> getPage(@RequestParam("type") OrderQueryTypeEnum type);

    @GetMapping("/order/getDetail/{id}")
    OrderDTO getDetail(@PathVariable("id") String orderId);

    @PostMapping("/order/cancelOrder/{id}")
    CancelOrderDTO cancelOrder(@PathVariable("id") String orderId);
}