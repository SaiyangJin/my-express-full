package com.github.computer114514.courier.vo;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PickUpVO {
    @NotEmpty(message ="请提交凭证")
    List<String> credList;
    @NotNull(message = "请选择您的任务")
    Long taskId;
    @NotNull(message = "请输入物品总量")
    Integer weight;
    @NotNull(message = "请输入物品体积")
    Integer volume;

}
