package com.github.computer114514.web.manager.controller.stats;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.web.manager.service.StatsWebService;
import com.github.computer114514.web.manager.vo.stats.StatsVO;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/manager/stats")
@Validated
public class StatsWebController {

    @Resource
    private StatsWebService statsWebService;

    @GetMapping("/overview")
    public ResponseEntity<StatsVO> getStats() {
        return ResponseEntity.success(statsWebService.getStats());
    }

    @GetMapping("/organ/{organId}")
    public ResponseEntity<StatsVO> getOrganStats(
            @PathVariable("organId") @NotNull(message = "机构ID不能为空") Long organId) {
        return ResponseEntity.success(statsWebService.getOrganStats(organId));
    }
}
