package com.github.computer114514.oms.domain.dto;

import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderDTO {
    private String id;
    private OrderStatusEnum status;

    private Long userId;

    private String senderName;
    private String senderPhone;
    private String senderAddress;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;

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

    private String itemInfo;
    private Integer estimateWeight;
    private Integer estimateVolume;
    private Integer weight;
    private Integer volume;
    private Integer totalPrice;

    private LocalDateTime cancelTime;
}
