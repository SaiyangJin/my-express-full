package com.github.computer114514.driver.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.ToStringSerializer;
import com.github.computer114514.driver.domain.enums.TransportTaskStatusEnum;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("transport_task")
public class TransportTaskEntity {

    /**
     * 主键 - 雪花算法生成
     * 加 @JsonSerialize 防止前端 JS 精度丢失
     */
    @TableId(type = IdType.ASSIGN_ID)
    @JsonSerialize(using = ToStringSerializer.class)
    private Long id;

    /** 业务单号 (给人看的) */
    private String taskNo;

    /**
     * 司機id
     */
    private Long driverId;

    /** 起点ID */
    private Long startId;

    /** 终点ID */
    private Long endId;

    /** 车辆ID */
    private Long truckId;

    /** 计划发车时间 */
    private LocalDateTime planLeavingTime;

    /** 实际发车时间 */
    private LocalDateTime leavingTime;

    /** 计划到达时间 */
    private LocalDateTime planArrivingTime;

    /** 实际到达时间 */
    private LocalDateTime arrivingTime;
    /**
     * 回车时间
     */
    private LocalDateTime backTime;

    /** 载重(kg) */
    private Integer weight;

    /** 体积(m³) */
    private Integer volume;

    /**
     * 状态: 1-待出发 2-运输中 3-已到达
     */
    private TransportTaskStatusEnum status;

    /**
     * 运输凭证
     */
    private String startCredList;

    private String endCredList;

    /**
     * 逻辑删除: 0-未删除 1-已删除
     * &#064;TableLogic  让 MP 自动处理逻辑删除
     */
    @TableLogic
    private Integer isDeleted;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}