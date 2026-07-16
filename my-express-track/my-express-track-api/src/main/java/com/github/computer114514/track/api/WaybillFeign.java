package com.github.computer114514.track.api;

import dto.RouteDTO;

public interface WaybillFeign {
    void generateWaybillByRoute(RouteDTO routeDTO);
}
