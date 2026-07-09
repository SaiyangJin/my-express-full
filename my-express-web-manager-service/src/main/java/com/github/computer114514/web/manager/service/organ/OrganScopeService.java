package com.github.computer114514.web.manager.service.organ;

import com.github.computer114514.web.manager.vo.mongo.OrganScopeVO;
import com.github.computer114514.web.manager.vo.organ.OrganVO;
import jakarta.validation.constraints.NotNull;

public interface OrganScopeService {

    OrganScopeVO getOrganScope(@NotNull(message = "id不能为空") Long id);

    void save(OrganScopeVO organScopeVO);

    void deleteOrganScope(@NotNull(message = "id不能为空") Long id);

}
