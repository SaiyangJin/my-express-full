package com.github.computer114514.dto.manager.organ;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.NonNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrganDTO {
    @NonNull
    private Long id;
    @NonNull
    private String name;
    @NonNull
    private Double latitude;//纬度
    @NonNull
    private Double longitude;//经度
    private Long parentId;
    /**
     * 1,2,3表示otc，ttc，agency
     */
    @NonNull
    private Integer type;

}
