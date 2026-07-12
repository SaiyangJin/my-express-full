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

}
