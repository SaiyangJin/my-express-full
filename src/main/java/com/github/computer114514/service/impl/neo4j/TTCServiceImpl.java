package com.github.computer114514.service.impl.neo4j;

import com.github.computer114514.domian.entity.node.TTCNodeEntity;
import com.github.computer114514.domian.entity.repository.TTCRepository;
import com.github.computer114514.service.neo4j.TTCService;
import jakarta.annotation.Resource;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TTCServiceImpl extends IServiceImpl<TTCRepository,TTCNodeEntity> implements TTCService {
    @Resource
    private TTCRepository ttcRepository;

    @Override
    public void createTTC(@Param("dto") Map<String,Object> dto){
        ttcRepository.createTTC(dto);
    }

    @Override
    public void updateTTC(Map<String, Object> dto) {
        ttcRepository.updateTTC(dto);
    }

    @Override
    public void createOrUpdateTTC(Map<String, Object> dto) {
        ttcRepository.createOrUpdateTTC(dto);
    }
}
