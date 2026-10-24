package com.github.computer114514.base.domain.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrganStatsRedisDTO {
    private StatsDTO statsDTO;
    private Long expireTime;
}
