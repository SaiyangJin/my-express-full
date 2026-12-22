package com.github.computer114514.transport.service.service;

import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;

import java.util.List;

/**
 * 运单跨服务编排：批量更新运单状态，并同步更新对应订单状态。
 */
public interface WayBillFlowService {

    void setWaybillStatusList(List<Long> list, WaybillStatusEnum waybillStatusEnum);
}
