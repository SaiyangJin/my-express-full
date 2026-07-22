package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.dto.RouteDTO;
import org.springframework.data.geo.Point;

import java.util.List;

public interface RouteService {
    void create(RouteDTO routeDTO);

    RouteDTO getRouteByOrderId(String orderId);
}
