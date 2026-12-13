package com.github.computer114514.transport.domain.dto;

import com.github.computer114514.common.dto.CoordinateDTO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RouteDTO {

    @NotNull(message = "起始机构ID不能为空")
    private Long startId;

    @NotBlank(message = "订单ID不能为空")
    private String orderId;

    @NotNull(message = "目的机构ID不能为空")
    private Long endId;

    private List<Long> organIdList;

    @Valid
    private List<CoordinateDTO> pointList;
}