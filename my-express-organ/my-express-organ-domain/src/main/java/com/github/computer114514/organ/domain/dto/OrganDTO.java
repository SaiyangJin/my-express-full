package com.github.computer114514.organ.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganDTO {

    private Long id; // 新增时不需要，修改时需要

    @NotBlank(message = "机构名称不能为空")
    private String name;

    @NotNull(message = "纬度不能为空")
    private Double latitude;

    @NotNull(message = "经度不能为空")
    private Double longitude;

    private Long parentId; // 顶级机构可以为空

    /**
     * 1,2,3 表示 otc, ttc, agency
     */
    @NotNull(message = "机构类型不能为空")
    private Integer type;
}