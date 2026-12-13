package com.github.computer114514.web.manager.vo.courier;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourierPageVO {
    @NotNull(message = "请输入一页数据量")
    private Integer pageSize;
    @NotNull(message = "请输入页码")
    private Integer pageNum;
}
