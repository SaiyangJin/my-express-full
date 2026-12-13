package com.github.computer114514.transport.service.convert;

import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.transport.service.entity.route.RouteEntity;
import jakarta.validation.Valid;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.geo.Point;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class PointConvert {
    @NotNull
    public List<CoordinateDTO> pointListToPoints(List<Point> points) {
        return points.stream()
                .map(this::toCoordinateDTO)
                .toList();
    }
    public CoordinateDTO toCoordinateDTO(Point point) {
        return CoordinateDTO.builder()
                .longitude(point.getX())
                .latitude(point.getY())
                .build();
    }

    public @Valid List<CoordinateDTO> lineToPointList(RouteEntity routeEntity) {
        return pointListToPoints(routeEntity.getLine().getCoordinates());
    }
}
