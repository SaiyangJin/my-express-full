package com.github.computer114514.scope.service.convert;

import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import com.github.computer114514.scope.service.entity.OrganScopeEntity;
import org.jetbrains.annotations.NotNull;
import org.springframework.data.geo.Point;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

/**
 * 只有这个类知道 GeoJsonPolygon 的内部结构，
 * Service 不再写 geoJsonPolygon.getCoordinates().get(0).getCoordinates()
 */
@Component
public class ScopeConverter {

    /**
     * GeoJsonPolygon 的第一个环就是外边界，getPoints() 直接返回这圈坐标点
     */
    public List<CoordinateDTO> toCoordinateList(GeoJsonPolygon polygon) {
        if (polygon == null || polygon.getCoordinates().isEmpty()) {
            return Collections.emptyList();
        }
        List<Point> points = polygon.getPoints();
        return pointListToPoints(points);
    }

    @NotNull
    private List<CoordinateDTO> pointListToPoints(List<Point> points) {
        return points.stream()
                .map(this::toCoordinateDTO)
                .toList();
    }

    private CoordinateDTO toCoordinateDTO(Point point) {
        return CoordinateDTO.builder()
                .longitude(point.getX())
                .latitude(point.getY())
                .build();
    }
}
