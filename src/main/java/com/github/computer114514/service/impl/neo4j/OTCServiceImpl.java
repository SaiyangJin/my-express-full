package com.github.computer114514.service.impl.neo4j;

import com.github.computer114514.domian.entity.neo4j.node.OTCNodeEntity;
import com.github.computer114514.mapper.neo4jRepository.OTCRepository;
import com.github.computer114514.service.neo4j.OTCService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OTCServiceImpl extends IServiceImpl<OTCRepository, OTCNodeEntity> implements OTCService {
    @Resource
    private OTCRepository otcRepository;
    @Override
    public void createOrUpdateOTC(Map<String, Object> dto) {
        otcRepository.createOrUpdateOTC(dto);
    }
}
