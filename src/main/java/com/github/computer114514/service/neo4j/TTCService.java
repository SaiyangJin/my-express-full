package com.github.computer114514.service.neo4j;

import com.github.computer114514.domian.entity.neo4j.node.TTCNodeEntity;
import org.springframework.data.repository.query.Param;

import java.util.Map;

public interface TTCService extends IService<TTCNodeEntity> {
    void createTTC(@Param("dto") Map<String,Object> dto);

    void updateTTC(@Param("dto") Map<String,Object> dto);

    void createOrUpdateTTC(@Param("dto") Map<String,Object> dto);
}
