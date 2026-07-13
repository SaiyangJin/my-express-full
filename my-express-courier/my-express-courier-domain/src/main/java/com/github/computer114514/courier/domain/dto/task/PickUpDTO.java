package com.github.computer114514.courier.domain.dto.task;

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
    @NotEmpty(message ="请提交凭证")
    List<String> credList;
    @NotNull(message = "请选择您的任务")
    Long taskId;
}
