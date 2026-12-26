package com.github.computer114514.driver.service.service.impl;

import com.github.computer114514.base.api.feign.BaseFeign;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskStartTransportDTO;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.driver.service.service.DriverService;
import com.github.computer114514.driver.service.service.TransportTaskFlowService;
import com.github.computer114514.driver.service.service.TransportTaskService;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import io.seata.spring.annotation.GlobalTransactional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class TransportTaskFlowServiceImpl implements TransportTaskFlowService {

    private final TransportTaskService transportTaskService;
    private final DriverService driverService;
    private final TransportFeign transportFeign;
    private final BaseFeign baseFeign;
    private final HolderUtil<BaseInfoDTO> holderUtil;

    /**
     * 开始运输：本地任务状态 + 本地司机状态，再远程更新运单/订单状态。
     */
    @Override
    @GlobalTransactional(name = "driver-start-transport", rollbackFor = Exception.class)
    @Transactional(rollbackFor = Exception.class)
    public void startTransport(TransportTaskStartTransportDTO transportTaskStartTransportDTO) {

        //1,更新本地运输任务状态（同服务同库，直接本地调用，不再 Feign 调自己）
        transportTaskService.startTransportLocal(transportTaskStartTransportDTO);

        //2,更新本地司机状态
        BaseInfoDTO driverBaseInfoDTO = holderUtil.get();
        driverService.setDriverStatus(driverBaseInfoDTO.getId(), DriverStatusEnum.TRANSPORTING);

        //3,远程更新运单状态（transport-service 内部再更新订单状态）
        List<Long> waybillIds = transportFeign.getFreightListByTaskId(transportTaskStartTransportDTO.getTaskId())
                .stream().map(TaskWaybillDTO::getWaybillId).toList();
        transportFeign.setWaybillStatusList(waybillIds, WaybillStatusEnum.IN_TRANSIT);
    }

    /**
     * 回车登记：本地任务完成 + 本地司机空闲，再远程更新卡车空闲。
     */
    @Override
    @GlobalTransactional(name = "driver-come-back", rollbackFor = Exception.class)
    @Transactional(rollbackFor = Exception.class)
    public void comeBackRegistry(Long taskId) {
        //1,更新本地任务状态并返回任务信息（truckId 在返回的 DTO 里）
        TransportTaskDTO transportTaskDTO = transportTaskService.comeBackRegistryLocal(taskId);

        //2,更新本地司机状态
        BaseInfoDTO driverBaseInfoDTO = holderUtil.get();
        driverService.setDriverStatus(driverBaseInfoDTO.getId(), DriverStatusEnum.RELAX);

        //3,远程更新卡车状态
        baseFeign.setTruckStatus(transportTaskDTO.getTruckId(), TruckStatusEnum.RELAX);
    }
}
