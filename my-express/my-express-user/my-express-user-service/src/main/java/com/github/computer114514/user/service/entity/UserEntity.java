package com.github.computer114514.user.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.computer114514.common.entity.BaseEntity;
import lombok.Data;
import lombok.EqualsAndHashCode;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("user")
public class UserEntity extends BaseEntity {
    @TableId("id")
    /**
     * 用户id(最重要)
     */
    private Long id;
    /**
     * 账号
     */
    private String account;

    private String password;

    private String salt;
    /**
     * 用户名
     */
    private  String userName;
    /**
     * 手机号
     */
    private String phoneNumber;
}
