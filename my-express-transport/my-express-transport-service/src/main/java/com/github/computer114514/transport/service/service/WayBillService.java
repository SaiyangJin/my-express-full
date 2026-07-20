package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;

public interface WayBillService {
    void generateWaybillByRoute(RouteDTO routeDTO);

    WayBillDTO getWaybillById(Long waybillId);

    boolean has(long waybillId);

}
