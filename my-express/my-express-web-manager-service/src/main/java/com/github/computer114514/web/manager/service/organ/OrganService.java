package com.github.computer114514.web.manager.service.organ;

import com.github.computer114514.common.vo.TreeVO;
import com.github.computer114514.web.manager.vo.organ.OrganTypeVO;
import com.github.computer114514.web.manager.vo.organ.OrganVO;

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
    OrganVO getById(Long id);

    List<OrganTypeVO> getOrganType();

    void create(OrganVO organVO);

    void update(OrganVO organVO);

    void delete(Long bid);
}
