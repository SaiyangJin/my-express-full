package com.github.computer114514.courier.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.computer114514.common.entity.BaseEntity;
import com.github.computer114514.courier.domain.enums.CourierTaskStatusEnum;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import lombok.*;

@Data
@Builder
@NoArgsConstructor      // 👈 新增：MyBatis-Plus 实例化需要无参构造
@AllArgsConstructor     // 👈 新增：配合 @Builder 使用
@EqualsAndHashCode(callSuper = false)
@TableName("courier_task")
public class CourierTaskEntity extends BaseEntity {

    /**
     * 主键id
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    /**
     * 关联订单号/运单号
     */
    @TableField("order_id")
    private String orderId;

    /**
     * 任务类型
     * 1取件，2派件
     */
    private CourierTaskTypeEnum taskType;

    /**
     * 运递员id
     */
    @TableField("courier_id")
    private Long courierId;

    /**
     * 客户姓名
     */
    @TableField("name")
    private String name;

    /**
     * 客户手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 详细用户地址
     */
    @TableField("address")
    private String address;

    /**
     * 物品信息(重量/体积/物品名)
     */
    @TableField("item_info")
    private String itemInfo;

    @TableField("estimate_weight")
    private Integer estimateWeight;

    @TableField("estimate_volume")
    private Integer estimateVolume;
    /**
     * 凭证列表
     */
    @TableField("cred_images")
    private String credImages;
    /**
     * 任务状态: 0-新建，1进程中，2已完成
     */
    @TableField("status")
    private CourierTaskStatusEnum status;

}