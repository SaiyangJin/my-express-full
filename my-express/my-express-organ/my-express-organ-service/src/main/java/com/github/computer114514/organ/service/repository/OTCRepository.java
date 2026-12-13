package com.github.computer114514.organ.service.repository;

import com.github.computer114514.organ.service.entity.neo4j.node.OTCNodeEntity;
import org.springframework.data.neo4j.repository.query.Query;
import org.springframework.data.repository.query.Param;

import java.util.Map;

public interface OTCRepository extends BaseRepository<OTCNodeEntity,Long> {
    //新建一级转运中心
//    @Query("""
//            merge (n:OTC {bid:$dto.firstBid})
//            on create set n.bid=$dto.firstBid, n.parentId=$dto.parentId
//            set n.longitude=$dto.longitude ,n.latitude=$dto.latitude , n.name=$dto.firstName
//            """)
//    void createOrUpdateOTC(@Param("dto") Map<String,Object> dto);

}
