package com.github.computer114514.transport.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

//运单任务对应表，是一个中台对象吧我觉得
@Data
@TableName("task_waybill")
public class TaskWaybillEntity {

    /**
     * 主键 - 数据库自增
     * 中间表不需要暴露给外部，自增足够
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /** 关联 transport_task.id */
    private Long taskId;

    /** 关联 waybill.id */
    private Long waybillId;

    /** 装车时间 */
    private LocalDateTime loadTime;

    private LocalDateTime createTime;
}