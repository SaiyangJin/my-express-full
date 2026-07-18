package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.service.entity.route.RouteEntity;
import com.github.computer114514.transport.service.repository.RouteRepository;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.service.service.RouteService;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.geo.GeoJsonLineString;
import org.springframework.stereotype.Service;
import org.springframework.data.geo.Point;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class TransportServiceImpl implements TransportFeign {

@Resource
private RouteService routeService;

    @Override
    public void create(RouteDTO routeDTO) throws RuntimeException{
        routeService.create(routeDTO);
    }
//    @Override
//    public void generateWaybillByRoute(RouteDTO routeDTO) {
//
//    }
}
