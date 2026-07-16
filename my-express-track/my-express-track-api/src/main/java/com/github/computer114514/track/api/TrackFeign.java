package com.github.computer114514.track.api;

import dto.RouteDTO;

//有什么要实现的方法？
public interface TrackFeign {
    void create(RouteDTO routeDTO);
}
