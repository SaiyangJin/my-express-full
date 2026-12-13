package com.github.computer114514.scope.service.service;

import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import jakarta.validation.constraints.NotNull;

public interface OrganScopeService {
    OrganScopeDTO getOrganScope(@NotNull(message = "id不能为空") Long id);

    void save(OrganScopeDTO organScopeDTO);

    void deleteOrganScope(@NotNull(message = "id不能为空") Long id);

    OrganScopeDTO getOrganByCoordinate(Double longitude, Double latitude);
}
