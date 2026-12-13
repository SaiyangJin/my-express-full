package com.github.computer114514.web.manager.service;

import com.github.computer114514.web.manager.vo.stats.StatsVO;

public interface StatsWebService {

    StatsVO getStats();

    StatsVO getOrganStats(Long organId);
}
