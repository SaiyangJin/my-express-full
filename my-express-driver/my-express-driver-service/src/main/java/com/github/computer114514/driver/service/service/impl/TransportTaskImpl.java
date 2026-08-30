package com.github.computer114514.driver.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.base.api.feign.BaseFeign;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.common.constant.RabbitMqConstant;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.GenerateIdUtil;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.dispatch.domain.dto.ArriveFreightPlanMsgDTO;
import com.github.computer114514.driver.api.feign.DriverFeign;
import com.github.computer114514.driver.domain.dto.DriverBaseInfoDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskArriveDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskStartTransportDTO;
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
import io.seata.spring.annotation.GlobalTransactional;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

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
    private DriverFeign driverFeign;
    @Resource
    private RabbitTemplate rabbitTemplate;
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
        return null;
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
        Long id = holderUtil.get().getId();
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
        transportTaskEntityBasePageDTO.setCount((long) list.size());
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
    public void startTransport(TransportTaskStartTransportDTO transportTaskStartTransportDTO) {
        //1,获取校验参数
        Long taskId = transportTaskStartTransportDTO.getTaskId();
        String credList = transportTaskStartTransportDTO.getStartCredList();
        if (!hasTask(taskId)) {
            throw new MyWebException(TransportTaskExceptionEnum.TASK_NOT_FOUND);
        }
        //2,存入数据库。
        lambdaUpdate().eq(TransportTaskEntity::getId, taskId)
                .set(TransportTaskEntity::getStartCredList, credList)
                .set(TransportTaskEntity::getLeavingTime, LocalDateTime.now())
                .set(TransportTaskEntity::getStatus,TransportTaskStatusEnum.PROCESSING)
                .update();
        //3,设置人员动态
        BaseInfoDTO driverBaseInfoDTO = holderUtil.get();
        driverFeign.setDriverStatus(driverBaseInfoDTO.getId(),DriverStatusEnum.TRANSPORTING);
        //4更新運單狀態。
        List<Long> list = transportFeign.getFreightListByTaskId(taskId).stream().map(TaskWaybillDTO::getWaybillId).toList();

        transportFeign.setWaybillStatusList(list,WaybillStatusEnum.IN_TRANSIT);
    }

    @Override
    public void arrive(TransportTaskArriveDTO transportTaskArriveDTO) {
        //1,获取校验参数
        Long taskId = transportTaskArriveDTO.getTaskId();
        String credList = transportTaskArriveDTO.getEndCredList();
        TransportTaskEntity transportTaskEntity = getById(taskId);
        if (ObjectUtil.isEmpty(transportTaskEntity)) {
            throw new MyWebException(TransportTaskExceptionEnum.TASK_NOT_FOUND);
        }
        //2,存入数据库。
        lambdaUpdate().eq(TransportTaskEntity::getId, taskId)
                .set(TransportTaskEntity::getEndCredList, credList)
                .set(TransportTaskEntity::getArrivingTime, LocalDateTime.now())
                .set(TransportTaskEntity::getStatus,TransportTaskStatusEnum.ARRIVED)
                .update();
        //到站咯，那就要处理一下货物的下一个归属啦
        //3,对应运单的任务，更改现在的id和下一个id，我觉得非常有必要再次引入msg，因为这是前端返回，不能太慢。

        //4,发送信息给对应arriveFreightPlan队列。
        ArriveFreightPlanMsgDTO arriveFreightPlanMsgDTO = new ArriveFreightPlanMsgDTO();
        arriveFreightPlanMsgDTO.setOrganId(transportTaskEntity.getEndId());
        List<Long> list = transportFeign.getFreightListByTaskId(taskId).stream().map(TaskWaybillDTO::getWaybillId).toList();
        arriveFreightPlanMsgDTO.setWayBillIdList(list);
        rabbitTemplate.convertAndSend(RabbitMqConstant.DISPATCH_DIRECT,RabbitMqConstant.DISPATCH_ARRIVE_FREIGHT_PLAN_ROUTE_KEY,arriveFreightPlanMsgDTO);

    }

    @Override
    @GlobalTransactional(name = "driver-come-back")
    public void comeBackRegistry(Long taskId) {
        //1,检查任务
        TransportTaskEntity transportTaskEntity = getById(taskId);
        if (ObjectUtil.isEmpty(transportTaskEntity)) {
            throw new MyWebException(TransportTaskExceptionEnum.TASK_NOT_FOUND);
        }
        //2,设置回车时间,更新
        lambdaUpdate().eq(TransportTaskEntity::getId, taskId)
                .set(TransportTaskEntity::getBackTime, LocalDateTime.now())
                .set(TransportTaskEntity::getStatus,TransportTaskStatusEnum.COMPLETED)
                .update();
        //3,设置人员状态和车辆状态。
        BaseInfoDTO driverBaseInfoDTO = holderUtil.get();
        driverFeign.setDriverStatus(driverBaseInfoDTO.getId(),DriverStatusEnum.RELAX);
        baseFeign.setTruckStatus(transportTaskEntity.getTruckId(), TruckStatusEnum.RELAX);
    }

    @Override
    public List<FreightDTO> getBatch(List<Long> waybillIdList) {
        //调用mp的batch方法，然后再BeanUtil一下。
        return transportTaskMapper.selectByIds(waybillIdList).stream()
                .map(one -> BeanUtil.copyProperties(one, FreightDTO.class))
                .collect(Collectors.toList());
    }
}
