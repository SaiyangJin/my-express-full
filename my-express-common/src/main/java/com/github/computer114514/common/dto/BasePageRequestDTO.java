package com.github.computer114514.common.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BasePageRequestDTO {
    @NotNull(message = "请输入一页数据量")
    private Integer pageSize;
    @NotNull(message = "请输入页码")
    private Integer pageNum;
}
