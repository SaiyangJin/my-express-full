package com.github.computer114514.domian.entity.repository;

import com.github.computer114514.dto.manager.organ.OrganDTO;

/**
 * 通用机构服务（无需标签）
 */
public interface OrganRepository {
    OrganDTO getByBid(Long bid);

    Long delete(Long bid);
}
