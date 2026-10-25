package com.github.computer114514.web.manager.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.base.api.feign.BaseFeign;
import com.github.computer114514.base.domain.dto.StatsDTO;
import com.github.computer114514.web.manager.service.StatsWebService;
import com.github.computer114514.web.manager.vo.stats.StatsVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class StatsWebServiceImpl implements StatsWebService {

    @Autowired
    private BaseFeign baseFeign;

    @Override
    public StatsVO getStats() {
        StatsDTO statsDTO = baseFeign.getStats();
        return BeanUtil.copyProperties(statsDTO, StatsVO.class);
    }

    @Override
    public StatsVO getOrganStats(Long organId) {
        StatsDTO statsDTO = baseFeign.getOrganStats(organId);
        return BeanUtil.copyProperties(statsDTO, StatsVO.class);
    }
}
