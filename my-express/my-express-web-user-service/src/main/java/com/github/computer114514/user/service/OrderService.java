package com.github.computer114514.user.service;

import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.oms.domain.dto.OrderQueryRequestDTO;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.user.vo.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface OrderService  {

    /**
     * 保存收货人信息
     * @param mailingSaveVO
     */
    void mailingSave(MailingSaveVO mailingSaveVO);

    /**
     * 获取价格
     * @param getPriceVO
     * @return
     */
    PriceVO getPrice(@Valid GetPriceVO getPriceVO);

    /**
     * 获取分页数据
     * @param type
     * @param orderQueryRequestDTO
     * @return
     */
    BasePageVO<OrderSimpleVO> getPage(OrderQueryTypeEnum type, OrderQueryRequestDTO orderQueryRequestDTO);

    /**
     * 获取订单详情
     * @param orderId
     * @return
     */
    OrderDetailVO getDetail(@NotNull(message = "请选择订单") String orderId);

    /**
     * 取消订单
     * @param orderId
     * @return
     */
    CancelOrderVO cancelOrder(@NotNull(message = "请选择订单") String orderId);

    /**
     * 查看物流轨迹
     * @param orderId
     * @return
     */
    TrackVO getTrack(@NotNull(message = "请选择订单") String orderId);
}
