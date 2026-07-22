package com.github.computer114514.transport.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.geo.Point;

import java.util.List;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RouteDTO {
    private  Long startId;
    private String orderId;
    private  Long endId;
    private List<Long> organIdList;
    private List<Point> pointList;
}
