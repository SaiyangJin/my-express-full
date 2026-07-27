package com.github.computer114514.common.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BasePageRequestDTO {

    @NotNull(message = "一页数据量不能为空！")
    private Integer pageSize;

    @NotNull(message = "页码不能为空！")
    private Integer pageNum;
}