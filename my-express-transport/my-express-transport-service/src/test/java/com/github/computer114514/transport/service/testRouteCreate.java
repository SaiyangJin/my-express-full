package com.github.computer114514.transport.service;

import com.github.computer114514.transport.service.repository.RouteRepository;
import com.github.computer114514.transport.service.config.TrackServiceConfig;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = TrackServiceConfig.class)
public class testRouteCreate {
    @Resource
    private RouteRepository routeRepository;

    @Test
    public void testCreate(){
//        List<Map<String, Object>> shortestPathNodes = routeRepository.findShortestPathNodes(2068882907082412035L, 2068879663379767300L);
//        System.out.println(shortestPathNodes);
//        trackService.create(2068882907082412035L,2068879663379767300L);

    }
}
