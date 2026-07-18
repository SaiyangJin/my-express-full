package com.github.computer114514.organ.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrganDTO {
    private Long id;
    private String name;
    private Double latitude;//纬度
    private Double longitude;//经度
    private Long parentId;
    /**
     * 1,2,3表示otc，ttc，agency
     */
    private Integer type;

}
