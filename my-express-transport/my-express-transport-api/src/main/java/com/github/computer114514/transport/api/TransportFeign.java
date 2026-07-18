package com.github.computer114514.transport.api;

import com.github.computer114514.transport.domain.dto.RouteDTO;

//有什么要实现的方法？
public interface TransportFeign {
    //规划路线
    void create(RouteDTO routeDTO);

    //根据路线生成运单
//    void generateWaybillByRoute(RouteDTO routeDTO);
}