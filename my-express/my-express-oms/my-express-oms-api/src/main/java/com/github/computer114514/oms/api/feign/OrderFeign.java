package com.github.computer114514.oms.api.feign;

import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.oms.domain.dto.*;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import jakarta.validation.constraints.NotEmpty;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.cloud.openfeign.SpringQueryMap;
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
    BasePageVO<OrderDTO> getPage (@RequestParam("type") OrderQueryTypeEnum type, @SpringQueryMap OrderQueryRequestDTO orderQueryRequestDTO
    );

    @GetMapping("/order/getDetail/{id}")
    OrderDTO getDetail(@PathVariable("id") String orderId);

    @PostMapping("/order/cancelOrder/{id}")
    CancelOrderDTO cancelOrder(@PathVariable("id") String orderId);

    /**
     * 根据订单ID列表获取订单列表,注意Feign客户端，查询参数orderIds必须写上@RequestParam，不然无法解析
     */
    @GetMapping("/order/getByOrderIds")
    List<OrderDTO> getBatch(@NotEmpty(message = "订单ID列表不能为空") @RequestParam List<String> orderIdList);

}