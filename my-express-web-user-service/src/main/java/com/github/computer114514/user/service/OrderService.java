package com.github.computer114514.user.service;

import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.user.vo.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public interface OrderService  {

    void mailingSave(MailingSaveVO mailingSaveVO);

    PriceVO getPrice(@Valid GetPriceVO getPriceVO);

    List<OrderSimpleVO> getPage(OrderQueryTypeEnum type);

    OrderDetailVO getDeatil(@NotNull(message = "请选择订单") String orderId);

    CancelOrderVO cancelOrder(@NotNull(message = "请选择订单") String orderId);
}
