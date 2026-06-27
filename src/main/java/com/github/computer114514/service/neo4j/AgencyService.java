package com.github.computer114514.service.neo4j;

import com.github.computer114514.domian.entity.neo4j.node.AgencyNodeEntity;
import org.springframework.data.repository.query.Param;

import java.util.Map;

public interface AgencyService extends IService<AgencyNodeEntity> {
    void createAgency(@Param("dto") Map<String,Object> dto);
    void updateAgency(@Param("dto") Map<String,Object> dto);
    void createOrUpdateAgency(@Param("dto") Map<String,Object> dto);


}
