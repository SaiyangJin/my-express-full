package com.github.computer114514.driver.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.base.api.feign.BaseFeign;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.common.constant.OutboxConstant;
import com.github.computer114514.common.constant.RabbitMqConstant;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.service.OutboxService;
import com.github.computer114514.common.utils.GenerateIdUtil;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.transport.domain.dto.ArriveFreightPlanMsgDTO;
import com.github.computer114514.driver.domain.dto.*;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.driver.domain.enums.TransportTaskExceptionEnum;
import com.github.computer114514.driver.domain.enums.TransportTaskStatusEnum;
import com.github.computer114514.driver.service.entity.TransportTaskEntity;
import com.github.computer114514.driver.service.mapper.TransportTaskMapper;
import com.github.computer114514.driver.service.service.TransportTaskService;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class TransportTaskImpl extends ServiceImpl<TransportTaskMapper, TransportTaskEntity>implements TransportTaskService {
    @Resource
    private GenerateIdUtil generateIdUtil;
    @Resource
    private OrganFeign organFeign;
    @Resource
    private BaseFeign baseFeign;
    @Resource
    private OutboxService outboxService;
    @Resource
    private HolderUtil<BaseInfoDTO> holderUtil;
    @Resource
    private TransportTaskMapper transportTaskMapper;
    @Resource
    private TransportFeign transportFeign;

    @Override
    public Long dispatchTransportTask(TransportTaskDTO transportTaskDTO) {
        //1,校验空逻辑给controller层吧！

        //2,校验一些关键的数据
        String taskNo = generateIdUtil.generateTransportTaskId();
        if (StrUtil.isBlank(taskNo)) {
            throw new MyException("运输任务id生成失败!");
        }
        Long startId = transportTaskDTO.getStartId();
        if (ObjectUtil.isEmpty(organFeign.getById(startId))) {
            throw new MyException("起点id错误!");
        }
        Long endId = transportTaskDTO.getEndId();
        if (ObjectUtil.isEmpty(organFeign.getById(endId))) {
            throw new MyException("终点id错误!");
        }
        Long truckId = transportTaskDTO.getTruckId();
        if (ObjectUtil.isEmpty(baseFeign.getByTruckId(truckId))) {
            throw new MyException("卡车id错误!");
        }

        //3,构建返回
        TransportTaskEntity transportTaskEntity = new TransportTaskEntity();
        transportTaskEntity.setTaskNo(taskNo);
        transportTaskEntity.setStartId(startId);
        transportTaskEntity.setEndId(endId);
        transportTaskEntity.setTruckId(truckId);
        transportTaskEntity.setDriverId(transportTaskDTO.getDriverId());
        //TODO 这边的预计到达时间应该取决于路线要花费的时间。
        transportTaskEntity.setPlanArrivingTime(LocalDateTime.now().plusHours(4));
        transportTaskEntity.setPlanLeavingTime(LocalDateTime.now().plusHours(2));
        transportTaskEntity.setWeight(transportTaskDTO.getWeight());
        transportTaskEntity.setVolume(transportTaskDTO.getVolume());
        transportTaskEntity.setStatus(TransportTaskStatusEnum.CREATED);

        save(transportTaskEntity);

        return transportTaskEntity.getId();
    }

    @Override
    public TransportTaskDTO getById(long taskId) {
        return BeanUtil.copyProperties(transportTaskMapper.selectById(taskId), TransportTaskDTO.class);
    }

    @Override
    public boolean hasTask(long taskId) {
        return lambdaQuery().eq(TransportTaskEntity::getId, taskId).count() > 0;
    }

    @Override
    public BasePageDTO<TransportTaskDTO> getPage(Integer pageNum, Integer pageSize, DriverQueryTypeEnum driverQueryTypeEnum) {
        if (ObjectUtil.isEmpty(driverQueryTypeEnum)) {
            throw new MyWebException(TransportTaskExceptionEnum.TYPE_ERROR);
        }
        Page<TransportTaskEntity> transportTaskEntityPage = new Page<>(pageNum, pageSize);
        //分页查询，构建条件
        LambdaQueryWrapper<TransportTaskEntity> transportTaskEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();
        Long id = holderUtil.getId();
        transportTaskEntityLambdaQueryWrapper.eq(TransportTaskEntity::getDriverId, id);
        switch (driverQueryTypeEnum) {
            case READY ->
                    transportTaskEntityLambdaQueryWrapper.eq(TransportTaskEntity::getStatus, TransportTaskStatusEnum.CREATED);
            case TRANSPORTING ->
                    transportTaskEntityLambdaQueryWrapper.eq(TransportTaskEntity::getStatus, TransportTaskStatusEnum.PROCESSING);
            case ARRIVED ->
                    transportTaskEntityLambdaQueryWrapper.eq(TransportTaskEntity::getStatus, TransportTaskStatusEnum.ARRIVED);
            default -> throw new MyWebException(TransportTaskExceptionEnum.TYPE_ERROR);
        }
        Page<TransportTaskEntity> page = page(transportTaskEntityPage, transportTaskEntityLambdaQueryWrapper);
        List<TransportTaskEntity> records = page.getRecords();
        List<TransportTaskDTO> list = records.stream().map(one -> BeanUtil.copyProperties(one, TransportTaskDTO.class)).toList();
        //分页对象
        BasePageDTO<TransportTaskDTO> transportTaskEntityBasePageDTO = new BasePageDTO<>();
        transportTaskEntityBasePageDTO.setList(list);
        transportTaskEntityBasePageDTO.setCount(page.getTotal());
        return transportTaskEntityBasePageDTO;
    }

    @Override
    @Cacheable(cacheNames = "transportTaskDetail",key = "#taskId")
    public TransportTaskDTO getTransportTaskDetail(Long taskId) {
        //1,校验taskId是否有对应任务
        TransportTaskEntity transportTaskEntity = getById(taskId);
        if (ObjectUtil.isEmpty(transportTaskEntity)) {
            throw new MyWebException(TransportTaskExceptionEnum.TASK_NOT_FOUND);
        }
        return BeanUtil.copyProperties(transportTaskEntity, TransportTaskDTO.class);
    }

    @Override
    public void startTransportLocal(TransportTaskStartTransportDTO transportTaskStartTransportDTO) {
        //只负责本地 transport_task 状态更新；跨服务编排交给 TransportTaskFlowService
        Long taskId = transportTaskStartTransportDTO.getTaskId();
        String credList = transportTaskStartTransportDTO.getStartCredList();
        if (!hasTask(taskId)) {
            throw new MyWebException(TransportTaskExceptionEnum.TASK_NOT_FOUND);
        }
        boolean update = lambdaUpdate().eq(TransportTaskEntity::getId, taskId)
                .set(TransportTaskEntity::getStartCredList, credList)
                .set(TransportTaskEntity::getLeavingTime, LocalDateTime.now())
                .set(TransportTaskEntity::getStatus, TransportTaskStatusEnum.PROCESSING)
                .eq(TransportTaskEntity::getStatus, TransportTaskStatusEnum.CREATED)
                .update();
        if (!update)
            throw new MyWebException(TransportTaskExceptionEnum.HAS_STARTED);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void arrive(TransportTaskArriveDTO transportTaskArriveDTO) {
        //1,获取校验参数
        Long taskId = transportTaskArriveDTO.getTaskId();
        String credList = transportTaskArriveDTO.getEndCredList();
        TransportTaskEntity transportTaskEntity = getById(taskId);
        if (ObjectUtil.isEmpty(transportTaskEntity)) {
            throw new MyWebException(TransportTaskExceptionEnum.TASK_NOT_FOUND);
        }

        //2,更新任务状态（CAS幂等更新）
        boolean update = lambdaUpdate().eq(TransportTaskEntity::getId, taskId)
                .set(TransportTaskEntity::getEndCredList, credList)
                .set(TransportTaskEntity::getArrivingTime, LocalDateTime.now())
                .set(TransportTaskEntity::getStatus, TransportTaskStatusEnum.ARRIVED)
                .eq(TransportTaskEntity::getStatus, TransportTaskStatusEnum.PROCESSING)
                .update();
        if (!update) {
            //2.1更新失败，状态不对
            throw new MyWebException(TransportTaskExceptionEnum.HAS_ARRIVED);
        }

        //3,到站流转
        ArriveFreightPlanMsgDTO arriveFreightPlanMsgDTO = new ArriveFreightPlanMsgDTO();
        arriveFreightPlanMsgDTO.setOrganId(transportTaskEntity.getEndId());
        List<Long> list = transportFeign.getFreightListByTaskId(taskId).stream().map(TaskWaybillDTO::getWaybillId).toList();
        arriveFreightPlanMsgDTO.setWayBillIdList(list);
        outboxService.save(OutboxConstant.BIZ_ARRIVE_TRIGGER_FREIGHT_PLAN + ":" + taskId,
                RabbitMqConstant.DISPATCH_DIRECT,
                RabbitMqConstant.DISPATCH_ARRIVE_FREIGHT_PLAN_ROUTE_KEY,
                arriveFreightPlanMsgDTO);
    }

    @Override
    public TransportTaskDTO comeBackRegistryLocal(Long taskId) {
        TransportTaskEntity transportTaskEntity = transportTaskMapper.selectById(taskId);
        if (ObjectUtil.isEmpty(transportTaskEntity)) {
            throw new MyWebException(TransportTaskExceptionEnum.TASK_NOT_FOUND);
        }
        lambdaUpdate().eq(TransportTaskEntity::getId, taskId)
                .set(TransportTaskEntity::getBackTime, LocalDateTime.now())
                .set(TransportTaskEntity::getStatus,TransportTaskStatusEnum.COMPLETED)
                .update();
        return BeanUtil.copyProperties(transportTaskEntity, TransportTaskDTO.class);
    }

    @Override
    public void removeTask(Long taskId) {
        removeById(taskId);
    }


}
