package com.github.computer114514.transport.service.mq;

import com.github.computer114514.common.constant.RabbitMqConstant;
import com.github.computer114514.transport.domain.dto.ArriveFreightPlanMsgDTO;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

/**
 * 运单到站流转消费者：只负责接收消息并调用本地 business 方法，
 * 原 dispatch-service 的到站流转逻辑已搬入 transport-service，与运单更新在同一个本地事务中。
 */
@Slf4j
@Component
public class ArriveFreightPlanListener {

    @Resource
    private WayBillService wayBillService;

    @RabbitListener(queues = RabbitMqConstant.DISPATCH_ARRIVE_FREIGHT_PLAN_QUEUE)
    public void arriveFreightPlan(ArriveFreightPlanMsgDTO arriveFreightPlanMsgDTO) {
        log.info("接收到运单到站流转消息: organId={}, waybillIds={}",
                arriveFreightPlanMsgDTO.getOrganId(), arriveFreightPlanMsgDTO.getWayBillIdList());
        wayBillService.arriveFreightPlan(arriveFreightPlanMsgDTO);
    }
}
