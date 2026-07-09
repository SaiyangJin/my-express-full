package com.github.computer114514.organ.service.service.impl;

import com.github.computer114514.organ.service.entity.neo4j.node.TTCNodeEntity;
import com.github.computer114514.organ.service.repository.TTCRepository;
import com.github.computer114514.organ.service.service.TTCService;
import jakarta.annotation.Resource;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TTCServiceImpl extends IServiceImpl<TTCRepository, TTCNodeEntity> implements TTCService {
//    @Resource
//    private TTCRepository ttcRepository;
//
//    @Override
//    public void createTTC(@Param("dto") Map<String,Object> dto){
//        ttcRepository.createTTC(dto);
//    }
//
//    @Override
//    public void updateTTC(Map<String, Object> dto) {
//        ttcRepository.updateTTC(dto);
//    }
//
//    @Override
//    public void createOrUpdateTTC(Map<String, Object> dto) {
//        ttcRepository.createOrUpdateTTC(dto);
//    }
}
