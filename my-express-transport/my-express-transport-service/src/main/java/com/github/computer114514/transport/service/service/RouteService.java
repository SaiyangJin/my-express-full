package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.dto.RouteDTO;

public interface RouteService {
    RouteDTO create(RouteDTO routeDTO);

    RouteDTO getRouteByOrderId(String orderId);
}
