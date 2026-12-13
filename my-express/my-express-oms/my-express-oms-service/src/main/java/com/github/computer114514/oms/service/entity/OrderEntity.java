package com.github.computer114514.oms.service.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.github.computer114514.common.entity.BaseEntity;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.SuperBuilder;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import java.time.LocalDateTime;

@EqualsAndHashCode(callSuper = false)
@TableName("user_order")
@Builder
@Data
public class OrderEntity extends BaseEntity {
   @TableId("id")
    private String id;
   private OrderStatusEnum status;

   private Long userId;

   private String senderName;
   private String senderPhone;
   private String senderAddress;
   private String receiverName;
   private String receiverPhone;
   private String receiverAddress;
   private String itemInfo;

   private Long senderOrganId;
   private String senderProvince;
   private String senderCity;
   private String senderRegion;
   private Double senderLongitude;
   private Double senderLatitude;
   private Long receiverOrganId;
   private String receiverProvince;
   private String receiverCity;
   private String receiverRegion;
   private Double receiverLongitude;
   private Double receiverLatitude;

   private Integer estimateWeight;
   private Integer estimateVolume;
   private Integer weight;
   private Integer volume;

   private LocalDateTime cancelTime;

}
