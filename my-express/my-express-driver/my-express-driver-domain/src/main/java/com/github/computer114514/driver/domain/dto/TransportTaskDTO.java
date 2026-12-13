package com.github.computer114514.driver.domain.dto;

import com.github.computer114514.driver.domain.enums.TransportTaskStatusEnum;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor // ⭐ 补上
@AllArgsConstructor // ⭐ 补上
public class TransportTaskDTO {

    private Long id; // 新增时不需要，修改时需要

    private String taskNo; // 任务编号，Service 层自动生成

    @NotNull(message = "司机ID不能为空")
    private Long driverId;

    @NotNull(message = "起始机构ID不能为空")
    private Long startId;

    @NotNull(message = "目的机构ID不能为空")
    private Long endId;

    @NotNull(message = "车辆ID不能为空")
    private Long truckId;

    private LocalDateTime planLeavingTime;

    private LocalDateTime leavingTime; // 实际出发时间，司机操作时设置

    private LocalDateTime planArrivingTime;

    private LocalDateTime arrivingTime; // 实际到达时间，司机操作时设置

    @Min(value = 0, message = "重量不能为负数")
    private Integer weight;

    @Min(value = 0, message = "体积不能为负数")
    private Integer volume;

    private TransportTaskStatusEnum status; // 状态由 Service 层设置

    private String startCredList; // 出发凭证，司机操作时设置

    private String endCredList; // 到达凭证，司机操作时设置

    private LocalDateTime createTime; // 数据库自动生成

    private LocalDateTime updateTime; // 数据库自动生成
}