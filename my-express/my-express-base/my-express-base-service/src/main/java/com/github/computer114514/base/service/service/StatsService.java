package com.github.computer114514.base.service.service;

import com.github.computer114514.base.domain.dto.StatsDTO;

public interface StatsService {

    StatsDTO getStats();

    StatsDTO getOrganStats(Long organId);
}
