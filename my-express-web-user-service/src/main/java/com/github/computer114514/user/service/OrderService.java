package com.github.computer114514.user.service;

import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.oms.domain.dto.OrderQueryRequestDTO;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.user.vo.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface OrderService  {

    void mailingSave(MailingSaveVO mailingSaveVO);

    PriceVO getPrice(@Valid GetPriceVO getPriceVO);

    BasePageVO<OrderSimpleVO> getPage(OrderQueryTypeEnum type, OrderQueryRequestDTO orderQueryRequestDTO);

    OrderDetailVO getDetail(@NotNull(message = "请选择订单") String orderId);

    CancelOrderVO cancelOrder(@NotNull(message = "请选择订单") String orderId);

    TrackVO getTrack(@NotNull(message = "请选择订单") String orderId);
}
