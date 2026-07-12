package com.github.computer114514.courier.service.entity;

import com.baomidou.mybatisplus.annotation.*;
import com.github.computer114514.common.entity.BaseEntity;
import com.github.computer114514.courier.domain.enums.CourierOnDutyEnum;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 快递员实体类
 */
@Data
@EqualsAndHashCode(callSuper = false)
@NoArgsConstructor
@AllArgsConstructor
@TableName("courier")
public class CourierEntity extends BaseEntity {


    /**
     * 快递员ID（雪花算法生成）
     */
    @TableId(value = "id", type = IdType.ASSIGN_ID)
    private Long id;

    @TableField("organ_bid")
    private Long organBid;
    /**
     * 账号
     */
    @TableField(value = "account", condition = SqlCondition.EQUAL)
    private String account;

    /**
     * 是否在岗
     * 0不在1在
     */
    @TableField(value = "on_duty", condition = SqlCondition.EQUAL)
    private CourierOnDutyEnum courierOnDutyEnum;
    /**
     * 姓名
     */
    @TableField("name")
    private String name;

    /**
     * 密码（加密后）
     */
    @TableField("password")
    private String password;

    /**
     * 密码盐值
     */
    @TableField("salt")
    private String salt;

    /**
     * 手机号
     */
    @TableField("phone")
    private String phone;

    /**
     * 状态：0-禁用，1-启用
     */
    @TableField("status")
    private Integer status;

    @TableField("app_image")
    private String appImage;


    /**
     * 删除标志：0-未删除，1-已删除
     */
    @TableLogic
    @TableField("delete_flag")
    private Integer deleteFlag;
}