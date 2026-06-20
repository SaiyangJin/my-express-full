package com.github.computer114514.domian.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.github.computer114514.common.entity.BaseEntity;
import com.github.computer114514.enums.CourierTaskStatusEnum;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@Builder
@EqualsAndHashCode(callSuper = false)
@TableName("courier_task")
public class CourierTaskEntity extends BaseEntity {
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField(value = "courier_id")
    /**
     * 运递员id
     */
    private Long courierId;

    /**
     * 取件地址
     */
    @TableField(value = "address")
    private String address;

    /**
     * 物品信息
     */
    @TableField("item_info")
    private String itemInfo;

    /**
     * 状态，0新建，1已取件
     */
    @TableField("status")
    private CourierTaskStatusEnum status;

}
