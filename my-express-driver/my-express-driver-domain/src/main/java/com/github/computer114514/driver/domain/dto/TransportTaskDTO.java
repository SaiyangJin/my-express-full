package com.github.computer114514.driver.domain.dto;

import com.github.computer114514.driver.domain.enums.TransportTaskStatusEnum;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
@Data
@Builder
public class TransportTaskDTO {
    private Long id;
    private String taskNo;
    private Long driverId;
    private Long startId;
    private Long endId;
    private Long truckId;
    private LocalDateTime planLeavingTime;
    private LocalDateTime leavingTime;
    private LocalDateTime planArrivingTime;
    private LocalDateTime arrivingTime;
    private Integer weight;
    private Integer volume;
    private TransportTaskStatusEnum status;
    private String startCredList;
    private String endCredList;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
