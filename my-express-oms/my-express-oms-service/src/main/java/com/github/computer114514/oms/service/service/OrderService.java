package com.github.computer114514.oms.service.service;

import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.oms.domain.dto.*;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import jakarta.validation.constraints.NotNull;

import java.util.ArrayList;
import java.util.List;

public interface OrderService {
    void save(MailingSaveDTO mailingSaveDTO);


    void setOrderStatus(String orderId, OrderStatusEnum orderStatusEnum);

    OrderDTO getByOrderId(String orderId);

    void onPickUp(String orderId, @NotNull(message = "请输入物品总量") Integer weight, @NotNull(message = "请输入物品体积") Integer volume);

    void setOrderStatusList(List<String> longs, OrderStatusEnum orderStatusEnum);

    Integer getPrice(GetPriceDTO getPriceDTO);

    BasePageVO<OrderDTO> getPage(OrderQueryTypeEnum type,OrderQueryRequestDTO orderQueryRequestDTO);

    OrderDTO getDetail(String orderId);

    CancelOrderDTO cancelOrder(@NotNull(message = "请选择订单") String orderId);

    List<OrderDTO> getBatch(List<String> orderIdList);
}
