package com.github.computer114514.scope.domain.dto;

import com.github.computer114514.common.dto.CoordinateDTO;
import lombok.Builder;
import lombok.Data;
import lombok.NonNull;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;

import java.util.List;

@Data
@Builder
public class CourierScopeDTO {
    private String name;

    private Long courierId;

    //存储于mongodb数据库的地理多边形数据
    private GeoJsonPolygon geoJsonPolygon;
}
