package com.github.computer114514.organ.service.entity.neo4j.line;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 路线实体类
 * 和你想象的不太一样，这个就是一条双向的路线，所以有一个id
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TransportLineEntity {
//    private Long id;
    private String  name ;
//    private Long  cost ;//分
//    private Long time ;//秒
//    private Long  distance;//距离m
    private Long  startId;
    private Long  endId;
    //路线类型1,干线，2支线，3接驳
    private Long type;

}
