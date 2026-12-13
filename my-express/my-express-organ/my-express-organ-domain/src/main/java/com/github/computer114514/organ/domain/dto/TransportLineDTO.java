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
public class TransportLineDTO {

    @NotBlank(message = "运输线名称不能为空")
    private String name;

    @NotNull(message = "起始机构ID不能为空")
    private Long firstId;

    @NotNull(message = "目的机构ID不能为空")
    private Long secondId;

    @NotNull(message = "运输线类型不能为空")
    private Integer type;

    private Long updateTime; // 更新时间，由 Service 或数据库自动维护
}