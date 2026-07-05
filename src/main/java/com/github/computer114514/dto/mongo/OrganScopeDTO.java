package com.github.computer114514.dto.mongo;

import com.github.computer114514.common.dto.CoordinateDTO;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrganScopeDTO {
    private Long id;
    private List<CoordinateDTO> coordinateList;
}
