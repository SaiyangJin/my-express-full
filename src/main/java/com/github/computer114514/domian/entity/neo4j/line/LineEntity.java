package com.github.computer114514.domian.entity.neo4j.line;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class LineEntity {
    private String  name ;
    private Long  bid;
    private Long  cost ;//分
    private Long time ;//秒
    private Long  distance;//距离m
    private Long  startId;
    private Long  endId;
}
