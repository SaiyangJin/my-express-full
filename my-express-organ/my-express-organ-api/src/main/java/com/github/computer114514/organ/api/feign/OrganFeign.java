package com.github.computer114514.organ.api.feign;

import com.github.computer114514.common.vo.TreeVO;
import com.github.computer114514.organ.domain.dto.BaseNodeDTO;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.dto.OrganTypeDTO;

import java.util.List;

public interface OrganFeign {
    /**
     *
     获得机构树
     */
    List<BaseNodeDTO> getAllOrgan();
    /**
     * 根据bid查询机构
     * @param bid
     * @return
     */
    OrganDTO getById(Long id);

    List<OrganTypeDTO> getOrganType();

    void create(OrganDTO organDTO);

    void update(OrganDTO organDTO);

    void delete(Long bid);

    OrganDTO getByCoordinate(double x, double y);
}
