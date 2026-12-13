package com.github.computer114514.driver.domain.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder // ⭐ 补上
@NoArgsConstructor // ⭐ 补上
@AllArgsConstructor // ⭐ 补上
public class TransportTaskStartTransportDTO {

    @NotBlank(message = "出发凭证不能为空")
    private String startCredList;

    @NotNull(message = "任务ID不能为空")
    private Long taskId;
}