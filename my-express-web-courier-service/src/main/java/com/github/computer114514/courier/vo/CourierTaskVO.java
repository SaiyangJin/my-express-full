package com.github.computer114514.courier.vo;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 快递员任务vo，给前端看的
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CourierTaskVO {
    private Long id;

    private Integer status;

    private String orderId;

    private String itemInfo;

    private String name;

    private String phone;

    private String address;

    private Integer estimateVolume;

    private Integer estimateWeight;
}
