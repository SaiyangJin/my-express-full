package com.github.computer114514.scope.domain.dto;

import com.github.computer114514.common.dto.CoordinateDTO;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@Builder
@AllArgsConstructor
public class OrganScopeDTO {
    private Long id;
    private List<CoordinateDTO> coordinateList;
}
