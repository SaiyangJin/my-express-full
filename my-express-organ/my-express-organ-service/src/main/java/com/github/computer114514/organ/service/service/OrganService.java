package com.github.computer114514.organ.service.service;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.domain.dto.BaseNodeDTO;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.dto.OrganTypeDTO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;

import java.util.List;

public interface OrganService {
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

    List<OrganDTO> getListByIds(List<Long> ids);
}
