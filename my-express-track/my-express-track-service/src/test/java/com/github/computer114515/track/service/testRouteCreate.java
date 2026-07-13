package com.github.computer114515.track.service;

import com.github.computer114514.track.service.entity.node.BaseNodeEntity;
import com.github.computer114514.track.service.repository.RouteRepository;
import com.github.computer114514.track.service.service.TrackService;
import com.github.computer114515.track.service.config.TrackServiceConfig;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;
import java.util.Map;

@SpringBootTest(classes = TrackServiceConfig.class)
public class testRouteCreate {
    @Resource
    private RouteRepository routeRepository;
    @Resource
    private TrackService trackService;
    @Test
    public void testCreate(){
//        List<Map<String, Object>> shortestPathNodes = routeRepository.findShortestPathNodes(2068882907082412035L, 2068879663379767300L);
//        System.out.println(shortestPathNodes);
//        trackService.create(2068882907082412035L,2068879663379767300L);

    }
}
