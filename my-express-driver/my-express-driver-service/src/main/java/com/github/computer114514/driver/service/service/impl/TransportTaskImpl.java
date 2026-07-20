package com.github.computer114514.driver.service.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.base.api.feign.TruckFeign;
import com.github.computer114514.common.utils.GenerateIdUtil;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.domain.enums.TransportTaskStatusEnum;
import com.github.computer114514.driver.api.feign.TransportTaskFeign;
import com.github.computer114514.driver.service.entity.TransportTaskEntity;
import com.github.computer114514.driver.service.mapper.TransportTaskMapper;
import com.github.computer114514.organ.api.feign.OrganFeign;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class TransportTaskImpl extends ServiceImpl<TransportTaskMapper, TransportTaskEntity> implements TransportTaskFeign {
    @Resource
    private GenerateIdUtil generateIdUtil;
    @Resource
    private OrganFeign organFeign;
    @Resource
    private TruckFeign truckFeign;


    @Override
    public Long dispatchTransportTask(TransportTaskDTO transportTaskDTO) {
        //1,校验空逻辑给controller层吧！

        //2,校验一些关键的数据
        String taskNo = generateIdUtil.generateTransportTaskId();
        if(StrUtil.isBlank(taskNo)){
            throw new RuntimeException("运输任务id生成失败!");
        }
        Long startId = transportTaskDTO.getStartId();
        if(ObjectUtil.isEmpty(organFeign.getById(startId))){
            throw new RuntimeException("起点id错误!");
        }
        Long endId = transportTaskDTO.getEndId();
        if(ObjectUtil.isEmpty(organFeign.getById(endId))){
            throw new RuntimeException("终点id错误!");
        }
        Long truckId = transportTaskDTO.getTruckId();
        if(ObjectUtil.isEmpty(truckFeign.getByTruckId(truckId))){
            throw new RuntimeException("卡车id错误!");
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
}
