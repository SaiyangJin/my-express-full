package com.github.computer114514.courier.domain.dto.task;

import jakarta.validation.constraints.Min;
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
public class PickUpDTO {

    @NotEmpty(message = "凭证图片列表不能为空")
    private List<String> credList;

    @NotNull(message = "任务ID不能为空")
    private Long taskId;

    @NotNull(message = "重量不能为空")
    @Min(value = 1, message = "重量必须大于0")
    private Integer weight;

    @NotNull(message = "体积不能为空")
    @Min(value = 1, message = "体积必须大于0")
    private Integer volume;
}