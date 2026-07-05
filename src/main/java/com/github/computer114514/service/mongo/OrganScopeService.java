package com.github.computer114514.service.mongo;

import com.github.computer114514.dto.manager.organ.OrganDTO;
import com.github.computer114514.dto.mongo.OrganScopeDTO;
import com.github.computer114514.vo.mongo.OrganScopeVO;
import jakarta.validation.constraints.NotNull;

public interface OrganScopeService {

    OrganScopeVO getOrganScope(@NotNull(message = "id不能为空") Long id);

    void save(OrganScopeDTO organScopeDTO);

    void deleteOrganScope(@NotNull(message = "id不能为空") Long id);

    OrganDTO getOrganByCoordinate(Double longitude, Double latitude);
}
