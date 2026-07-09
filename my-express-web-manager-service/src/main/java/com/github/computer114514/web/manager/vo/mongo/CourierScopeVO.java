package com.github.computer114514.web.manager.vo.mongo;

import com.github.computer114514.common.dto.CoordinateDTO;
import lombok.Builder;
import lombok.Data;
import org.springframework.data.mongodb.core.geo.GeoJsonPolygon;

import java.util.List;

@Data
@Builder
public class CourierScopeVO {
    private Long courierId;
    //存储于mongodb数据库的地理多边形数据
    private List<CoordinateDTO> coordinateList;
}
