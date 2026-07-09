package com.github.computer114514.organ.service.service.impl;

import com.github.computer114514.organ.service.entity.neo4j.node.OTCNodeEntity;
import com.github.computer114514.organ.service.repository.OTCRepository;
import com.github.computer114514.organ.service.service.OTCService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class OTCServiceImpl extends IServiceImpl<OTCRepository, OTCNodeEntity> implements OTCService {
//    @Resource
//    private OTCRepository otcRepository;
//    @Override
//    public void createOrUpdateOTC(Map<String, Object> dto) {
//        otcRepository.createOrUpdateOTC(dto);
//    }
}
