package com.github.computer114514.service.neo4j;

import com.github.computer114514.domian.entity.neo4j.node.OTCNodeEntity;
import org.springframework.data.repository.query.Param;

import java.util.Map;

public interface OTCService extends IService<OTCNodeEntity> {
    void createOrUpdateOTC(@Param("dto") Map<String,Object> dto);
}
