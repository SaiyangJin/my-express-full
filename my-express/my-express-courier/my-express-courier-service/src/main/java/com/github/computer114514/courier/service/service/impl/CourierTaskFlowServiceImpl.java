package com.github.computer114514.courier.service.service.impl;

import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchDTO;
import com.github.computer114514.courier.service.service.CourierTaskFlowService;
import com.github.computer114514.courier.service.service.CourierTaskService;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CourierTaskFlowServiceImpl implements CourierTaskFlowService {

    private final CourierTaskService courierTaskService;
    private final OrderFeign orderFeign;

    /**
     * 派件完成：本地任务完成 + 远程订单完成，作为一个 Seata 全局事务。
     */
    @Override
    @GlobalTransactional(name = "courier-dispatch", rollbackFor = Exception.class)
    @Transactional(rollbackFor = Exception.class)
    public CourierTaskDTO dispatch(DispatchDTO dispatchDTO) {
        //1,完成本地快递员任务
        CourierTaskDTO courierTaskDTO = courierTaskService.dispatchLocal(dispatchDTO);

        //2,远程更新订单状态
        orderFeign.setOrderStatus(courierTaskDTO.getOrderId(), OrderStatusEnum.COMPLETED);

        return courierTaskDTO;
    }
}
