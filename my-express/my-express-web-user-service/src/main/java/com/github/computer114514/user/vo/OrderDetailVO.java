package com.github.computer114514.user.vo;

import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class OrderDetailVO {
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

    private Integer estimateWeight;
    private Integer estimateVolume;
    private Integer weight;
    private Integer volume;

    private LocalDateTime cancelTime;

}
