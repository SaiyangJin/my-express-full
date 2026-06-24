package com.github.computer114514.domian.entity.repository;

import com.github.computer114514.domian.entity.node.TTCNodeEntity;
import org.springframework.data.neo4j.core.schema.Node;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.Optional;
public interface TTCRepository extends BaseRepository<TTCNodeEntity,Long> {
    //新建二级转运中心
    @Query("""
            merge (n:TTC {bid:$dto.firstBid})
            on create set n.bid=$dto.firstBid\s
            set n.longitude=$dto.longitude ,n.latitude=$dto.latitude , n.name=$dto.firstName
            MERGE (m:OTC {bid:$dto.endBid})\s
            MERGE (n)-[p1:IN_LINE {bid:$dto.inBid, name:$dto.inName, cost:$dto.inCost, time:$dto.inTime, distance:$dto.inDistance, startId:$dto.inStartId, endId:$dto.inEndId}]->(m)
            MERGE (m)-[p2:OUT_LINE {bid:$dto.outBid, name:$dto.outName, cost:$dto.outCost, time:$dto.outTime, distance:$dto.outDistance, startId:$dto.outStartId, endId:$dto.outEndId}]->(n)\s
            """)
    void createTTC(@Param("dto") Map<String,Object> dto);

    @Query("""
            merge (n:TTC {bid:$dto.firstBid})
            on create set n.bid=$dto.firstBid\s
            set n.longitude=$dto.longitude ,n.latitude=$dto.latitude , n.name=$dto.firstName
            """)
    void updateTTC(@Param("dto") Map<String,Object> dto);

    @Query("""
            merge (n:TTC {bid:$dto.firstBid})
            on create set n.bid=$dto.firstBid, n.parentId=$dto.parentId
            set n.longitude=$dto.longitude ,n.latitude=$dto.latitude , n.name=$dto.firstName
            """)
    void createOrUpdateTTC(@Param("dto") Map<String,Object> dto);
}
