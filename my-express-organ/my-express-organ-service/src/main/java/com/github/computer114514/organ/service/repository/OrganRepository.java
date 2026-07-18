package com.github.computer114514.organ.service.repository;


import com.github.computer114514.organ.domain.dto.OrganDTO;

/**
 * 通用机构服务（无需标签）
 */
public interface OrganRepository {
    OrganDTO getByBid(Long bid);

    Long delete(Long bid);

    OrganDTO getByCoordinate(double x, double y);
}
