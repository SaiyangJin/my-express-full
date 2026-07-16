package com.github.computer114514.track.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import enums.WaybillStatusEnum;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 运单实体类
 */
@Data
@TableName("waybill")
public class WaybillEntity {

    /**
     * 主键ID (运单号ID)
     * 使用雪花算法自动生成
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 对应订单号
     */
    private String orderId;

    /**
     * 起始地机构ID
     */
    private Long startOrganId;

    /**
     * 终止地机构ID
     */
    private Long endOrganId;

    /**
     * 目前在的机构ID
     */
    private Long currentOrganId;

    /**
     * 下一个机构ID
     */
    private Long nextOrganId;

    /**
     * 状态: 1-新建, 2-到达节点, 3-运输中, 4-到达终点
     */
    private WaybillStatusEnum status;

    /**
     * 创建时间
     */
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}