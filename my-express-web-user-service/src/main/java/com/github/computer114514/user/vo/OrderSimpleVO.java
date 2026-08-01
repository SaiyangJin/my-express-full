package com.github.computer114514.user.vo;

import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import lombok.Data;

@Data
public class OrderSimpleVO {
    private String id;
    private OrderStatusEnum status;

    private String senderName;
    private String senderPhone;
    private String senderAddress;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;

    private String itemInfo;
}
