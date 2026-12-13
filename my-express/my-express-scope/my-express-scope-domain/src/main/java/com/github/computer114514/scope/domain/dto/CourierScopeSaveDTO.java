package com.github.computer114514.scope.domain.dto;

import com.github.computer114514.common.dto.CoordinateDTO;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

import java.util.List;
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierScopeSaveDTO {
    @NotNull(message = "id不能为空")
    private Long id;
    @NotEmpty(message = "坐标不能为空")
    @Size(min=4,message = "作业范围必须由四个以上坐标组成!")
    private List<CoordinateDTO> coordinateList;
}
