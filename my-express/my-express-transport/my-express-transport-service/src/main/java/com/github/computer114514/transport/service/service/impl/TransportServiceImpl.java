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
    public void generateRouteAndWaybill(RouteDTO routeDTO) {
        // 调用路线规划服务生成路线（其实是查操作了现在）
        RouteDTO newRouteDTO = routeService.create(routeDTO);
        // 调用运单生成服务生成运单
        wayBillService.generateWaybillByRoute(newRouteDTO);
    }
}
