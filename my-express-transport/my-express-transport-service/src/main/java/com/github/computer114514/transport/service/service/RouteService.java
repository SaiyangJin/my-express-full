package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.dto.RouteDTO;

public interface RouteService {
    /**
     * 规划并且创建路线
     * @param routeDTO
     * @return
     */
    RouteDTO create(RouteDTO routeDTO);

    /**
     * 根据订单id获取路线
     * @param orderId
     * @return
     */
    RouteDTO getRouteByOrderId(String orderId);
}
