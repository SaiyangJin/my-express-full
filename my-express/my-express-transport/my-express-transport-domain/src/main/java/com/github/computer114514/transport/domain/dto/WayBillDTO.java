package com.github.computer114514.transport.domain.dto;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import lombok.Data;

import java.time.LocalDateTime;
@Data
public class WayBillDTO {

    private Long id;

    private String orderId;


    private Long startOrganId;


    private Long endOrganId;


    private Long currentOrganId;


    private Long nextOrganId;

    private Integer weight;
    private Integer volume;

    /**
     * 状态: 1-新建, 2-到达节点, 3-运输中, 4-到达终点
     */
    private WaybillStatusEnum status;


    private LocalDateTime createTime;


    private LocalDateTime updateTime;
}
