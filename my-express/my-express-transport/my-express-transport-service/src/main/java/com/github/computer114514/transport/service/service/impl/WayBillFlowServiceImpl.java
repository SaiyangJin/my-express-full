package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.collection.CollUtil;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import com.github.computer114514.transport.service.service.WayBillFlowService;
import com.github.computer114514.transport.service.service.WayBillService;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WayBillFlowServiceImpl implements WayBillFlowService {

    private final WayBillService wayBillService;
    private final OrderFeign orderFeign;

    /**
     * 批量更新运单状态并同步更新订单状态，作为一个 Seata 全局事务。
     */
    @Override
    @GlobalTransactional(name = "waybill-set-status-list", rollbackFor = Exception.class)
    @Transactional(transactionManager = "dataSourceTransactionManager", rollbackFor = Exception.class)
    public void setWaybillStatusList(List<Long> list, WaybillStatusEnum waybillStatusEnum) {
        //1,本地更新运单状态，返回对应的订单id列表
        List<String> orderIds = wayBillService.setWaybillStatusListLocal(list, waybillStatusEnum);

        //2,远程更新订单状态
        if (CollUtil.isNotEmpty(orderIds)) {
            orderFeign.setOrderStatusList(orderIds, OrderStatusEnum.TRANSPORTING);
        }
    }
}
