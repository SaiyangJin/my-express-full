package com.github.computer114514.base.service.controller;

import com.github.computer114514.base.domain.dto.StatsDTO;
import com.github.computer114514.base.service.service.StatsService;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/base/stats")
@Validated
public class StatsController {

    @Resource
    private StatsService statsService;

    @GetMapping("/overview")
    public StatsDTO getStats() {
        return statsService.getStats();
    }

    @GetMapping("/organ/{organId}")
    public StatsDTO getOrganStats(
            @PathVariable("organId") @NotNull(message = "机构ID不能为空") Long organId) {
        return statsService.getOrganStats(organId);
    }
}
