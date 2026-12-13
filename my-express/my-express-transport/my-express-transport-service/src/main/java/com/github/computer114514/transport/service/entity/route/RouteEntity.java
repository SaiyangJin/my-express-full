package com.github.computer114514.transport.service.entity.route;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.mongodb.core.annotation.Collation;
import org.springframework.data.mongodb.core.geo.GeoJsonLineString;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.neo4j.core.schema.Id;

import java.util.List;

@Document(collection = "my_express_route")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class RouteEntity {
    @Id
    private String _id;
    private Long startId;
    private String orderId;
    private GeoJsonLineString line;
    private Long endId;
    private List<Long> organIdList;
}
