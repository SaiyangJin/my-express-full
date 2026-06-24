package com.github.computer114514.service.impl.neo4j;

import com.github.computer114514.domian.entity.node.AgencyNodeEntity;
import com.github.computer114514.domian.entity.repository.AgencyRepository;
import com.github.computer114514.service.neo4j.AgencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AgencyServiceImpl extends IServiceImpl<AgencyRepository, AgencyNodeEntity> implements AgencyService {
    @Autowired
    private AgencyRepository agencyRepository;


    @Override
    public void createAgency(Map<String, Object> dto) {
        agencyRepository.createAgency(dto);
    }
    @Override
    public void updateAgency(Map<String, Object> dto) {
        agencyRepository.updateAgency(dto);
    }

    @Override
    public void createOrUpdateAgency(Map<String, Object> dto) {
        agencyRepository.createOrUpdateAgency(dto);
    }
}
