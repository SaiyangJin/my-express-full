package com.github.computer114514.web.manager.vo.mongo;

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
public class OrganScopeVO {
    private Long organId;
    private List<CoordinateDTO> coordinateList;
}
