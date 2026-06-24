package com.github.computer114514.service.manager;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.TreeVO;
import com.github.computer114514.dto.manager.organ.OrganDTO;
import com.github.computer114514.vo.manager.organ.OrganTypeVO;

import java.util.List;

/**
 *
 机构接口
 */
public interface OrganService {
    /**
     *
     获得机构树
     */
   List<TreeVO> getOrganTree();

    /**
     * 根据bid查询机构
     * @param bid
     * @return
     */
    OrganDTO getById(Long id);

    List<OrganTypeVO> getOrganType();

    void create(OrganDTO organDTO);

    void update(OrganDTO organDTO);

    boolean delete(Long bid);
}
