package com.github.computer114514.organ.service.entity.neo4j.node;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.neo4j.core.schema.GeneratedValue;
import org.springframework.data.neo4j.core.schema.Id;
import org.springframework.data.neo4j.core.schema.Node;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class BaseNodeEntity {
    @Id
    @GeneratedValue
    private Long id;
    private String name;
    private Long bid;
    private double latitude;//纬度
    private double longitude;//经度
    private Long parentId;
}
