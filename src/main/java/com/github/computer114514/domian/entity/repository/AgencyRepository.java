package com.github.computer114514.domian.entity.repository;


//营业部的crud操作
import com.github.computer114514.domian.entity.node.AgencyNodeEntity;
import com.github.computer114514.domian.entity.node.BaseNodeEntity;
import com.github.computer114514.domian.entity.node.TTCNodeEntity;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Map;

public interface AgencyRepository extends BaseRepository<AgencyNodeEntity, Long> {
    //新建营业部
    @Query("""
            merge (n:AGENCY {bid:$dto.firstBid})
            on create set n.bid=$dto.firstBid\s
            set n.longitude=$dto.longitude ,n.latitude=$dto.latitude , n.name=$dto.firstName
            MERGE (m:TTC {bid:$dto.endBid})\s
            MERGE (n)-[p1:IN_LINE {bid:$dto.inBid, name:$dto.inName, cost:$dto.inCost, time:$dto.inTime, distance:$dto.inDistance, startId:$dto.inStartId, endId:$dto.inEndId}]->(m)
            MERGE (m)-[p2:OUT_LINE {bid:$dto.outBid, name:$dto.outName, cost:$dto.outCost, time:$dto.outTime, distance:$dto.outDistance, startId:$dto.outStartId, endId:$dto.outEndId}]->(n)\s
            """)
    void createAgency(@Param("dto") Map<String,Object> dto);

    @Query("""
            merge (n:AGENCY {bid:$dto.firstBid})
            on create set n.bid=$dto.firstBid\s
            set n.longitude=$dto.longitude ,n.latitude=$dto.latitude , n.name=$dto.firstName
            """)
    void updateAgency(@Param("dto") Map<String,Object> dto);


    @Query("""
            merge (n:AGENCY {bid:$dto.firstBid})
            on create set n.bid=$dto.firstBid , n.parentId=$dto.parentId
            set n.longitude=$dto.longitude ,n.latitude=$dto.latitude , n.name=$dto.firstName
            """)
    void createOrUpdateAgency(@Param("dto") Map<String,Object> dto);
}
