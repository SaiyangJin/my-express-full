package com.github.computer114514.transport.service.repository;

import com.github.computer114514.transport.service.entity.node.BaseNodeEntity;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Map;

//路线规划DAO层
public interface RouteRepository extends Neo4jRepository<BaseNodeEntity,Long> {
    @Query("match p=shortestPath((n {bid:$startBid})-[*1..10]->(m {bid:$endBid})) UNWIND nodes(p) as node return node")
    //{name=东城营业部, bid=2068882907082412035, parentId=2068882907082412034,
        // latitude=39.928359, longitude=116.51633}
    List<Map<String, Object>> findShortestPathNodes(@Param("startBid") Long startBid, @Param("endBid") Long endBid);
}
