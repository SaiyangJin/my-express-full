package com.github.computer114514.base.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("truck_driver")
@Data
@Builder
public class TruckDriverEntity {
    @TableId("id")
    private Integer id;

    private Long truckId;

    private Long driverId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
