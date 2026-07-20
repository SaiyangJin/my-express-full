package com.github.computer114514.base.service.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("address_book")
public class AddressBookEntity {

    /**
     * 主键(雪花算法)
     */
    @TableId(type = IdType.ASSIGN_ID)
    private Long id;

    private Long userId;
    /**
     * 姓名
     */
    private String name;

    /**
     * 详细地址
     */
    private String address;

    /**
     * 手机号
     */
    private String phone;

    /**
     * 是否默认 1是 0不是
     */
    private Integer isDefault;

    /**
     * 创建时间 (注意：不使用MP自动填充，需在业务代码中手动set)
     */
    private LocalDateTime createTime;

    /**
     * 更新时间 (注意：不使用MP自动填充，需在业务代码中手动set)
     */
    private LocalDateTime updateTime;
}