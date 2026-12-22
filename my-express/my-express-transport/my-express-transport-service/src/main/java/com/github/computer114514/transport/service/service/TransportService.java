package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.dto.RouteDTO;

/**
 * 运输用例编排：规划路线并生成运单。
 */
public interface TransportService {

    /**
     *
     * @param routeDTO
     */
    void generateRouteAndWaybill(RouteDTO routeDTO);
}
