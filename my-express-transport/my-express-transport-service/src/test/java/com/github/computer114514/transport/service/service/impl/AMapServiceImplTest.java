package com.github.computer114514.transport.service.service.impl;

import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.transport.service.mapper.TaskWaybillMapper;
import com.github.computer114514.transport.service.mapper.WayBillMapper;
import com.github.computer114514.transport.service.repository.RouteRepository;
import com.github.computer114514.transport.service.service.MapService;
import com.github.computer114514.transport.service.service.TaskWayBillFeign;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;

import java.util.ArrayList;
import java.util.List;

@SpringBootTest
class AMapServiceImplTest {
    @Resource
    private MapService mapService;

    @MockBean
    private RouteRepository routeRepository;
    @MockBean
    private WayBillMapper WayBillMapper;
    @MockBean
    private TaskWaybillMapper taskWaybillMapper;


    @Test
    public void driverPlan(){
        List<CoordinateDTO> coordinateList = new ArrayList<>();

        // 北京 → 上海 真实国道高速沿线 GCJ02坐标
        CoordinateDTO p1 = new CoordinateDTO();
        p1.setLatitude(39.9042);
        p1.setLongitude(116.4074);
        coordinateList.add(p1);

        CoordinateDTO p2 = new CoordinateDTO();
        p2.setLatitude(39.1327);
        p2.setLongitude(117.2010);
        coordinateList.add(p2);

        CoordinateDTO p3 = new CoordinateDTO();
        p3.setLatitude(38.0428);
        p3.setLongitude(114.5137);
        coordinateList.add(p3);

        CoordinateDTO p4 = new CoordinateDTO();
        p4.setLatitude(36.6782);
        p4.setLongitude(117.0089);
        coordinateList.add(p4);

        CoordinateDTO p5 = new CoordinateDTO();
        p5.setLatitude(34.7566);
        p5.setLongitude(113.6401);
        coordinateList.add(p5);

        CoordinateDTO p6 = new CoordinateDTO();
        p6.setLatitude(33.6201);
        p6.setLongitude(117.0176);
        coordinateList.add(p6);

        CoordinateDTO p7 = new CoordinateDTO();
        p7.setLatitude(32.3958);
        p7.setLongitude(118.7777);
        coordinateList.add(p7);

        CoordinateDTO p8 = new CoordinateDTO();
        p8.setLatitude(31.2304);
        p8.setLongitude(121.4737);
        coordinateList.add(p8);

        mapService.driverRoutePlan(coordinateList);
    }

}