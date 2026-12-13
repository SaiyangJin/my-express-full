package com.github.computer114514.courier.vo;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DispatchVO {
    @NotNull(message = "请选择任务")
    Long taskId;
}
