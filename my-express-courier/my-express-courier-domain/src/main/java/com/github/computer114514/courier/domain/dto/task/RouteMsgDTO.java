package com.github.computer114514.courier.domain.dto.task;

import lombok.Data;

@Data
public class RouteMsgDTO {
    private  Long startBid;
    private String orderId;
    private  Long endBid;
}
