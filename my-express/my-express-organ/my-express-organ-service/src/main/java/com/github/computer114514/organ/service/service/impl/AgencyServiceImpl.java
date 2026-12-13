package com.github.computer114514.organ.service.service.impl;


import com.github.computer114514.organ.service.entity.neo4j.node.AgencyNodeEntity;
import com.github.computer114514.organ.service.repository.AgencyRepository;
import com.github.computer114514.organ.service.service.AgencyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AgencyServiceImpl extends IServiceImpl<AgencyRepository, AgencyNodeEntity> implements AgencyService {
}
