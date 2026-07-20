package com.github.computer114514.base.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;

@TableName("truck_courier")
@Data
@Builder
public class TruckCourierEntity {
    @TableId("id")
    private Integer id;

    private Long truckId;

    private Long courierId;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
