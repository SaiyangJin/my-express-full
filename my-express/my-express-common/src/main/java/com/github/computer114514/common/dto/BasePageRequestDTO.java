package com.github.computer114514.common.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.web.bind.annotation.RequestParam;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BasePageRequestDTO {
    @Schema(description = "分页大小" ,example = "10")
    @NotNull(message = "一页数据量不能为空！")
    private Integer pageSize;

    @Schema(description = "页码" ,example = "1")
    @NotNull(message = "页码不能为空！")
    private Integer pageNum;
}