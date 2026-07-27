package com.github.computer114514.oms.domain.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor // ⭐ 补上
@AllArgsConstructor // ⭐ 补上
public class GetPriceDTO {

    @NotBlank(message = "起始地址不能为空")
    private String startAddress;

    @NotBlank(message = "目的地址不能为空")
    private String endAddress;

    @NotNull(message = "重量不能为空")
    @Min(value = 1, message = "重量必须大于0")
    private Integer weight;

    @NotNull(message = "体积不能为空")
    @Min(value = 1, message = "体积必须大于0")
    private Integer volume;
}