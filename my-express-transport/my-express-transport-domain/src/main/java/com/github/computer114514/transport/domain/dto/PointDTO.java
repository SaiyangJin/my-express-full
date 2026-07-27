package com.github.computer114514.transport.domain.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PointDTO {

    @NotNull(message = "经度不能为空")
    private Double longitude; // 对应 Point 的 x

    @NotNull(message = "纬度不能为空")
    private Double latitude;  // 对应 Point 的 y
}