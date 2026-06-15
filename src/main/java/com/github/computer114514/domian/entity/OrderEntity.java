package com.github.computer114514.domian.entity;

import com.baomidou.mybatisplus.annotation.TableName;
import com.github.computer114514.common.entity.BaseEntity;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = false)
@TableName("user_order")
@Builder
@Data
public class OrderEntity extends BaseEntity {
    private String id;
   private String senderName;
   private String senderPhone;
   private String senderAddress;
   private String receiverName;
   private String receiverPhone;
   private String receiverAddress;
   private String itemInfo;
}
