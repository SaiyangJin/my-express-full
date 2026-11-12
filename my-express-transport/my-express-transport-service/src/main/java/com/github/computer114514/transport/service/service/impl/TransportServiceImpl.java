package com.github.computer114514.transport.service.service.impl;

import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.service.service.RouteService;
import com.github.computer114514.transport.service.service.TransportService;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

/**
 * 运输用例编排：路线规划 + 运单生成。
 */
@Service
public class TransportServiceImpl implements TransportService {

    @Resource
    private RouteService routeService;

    @Resource
    private WayBillService wayBillService;

    @Override
    public void create(RouteDTO routeDTO) {
        RouteDTO newRouteDTO = routeService.create(routeDTO);
        wayBillService.generateWaybillByRoute(newRouteDTO);
    }
}
