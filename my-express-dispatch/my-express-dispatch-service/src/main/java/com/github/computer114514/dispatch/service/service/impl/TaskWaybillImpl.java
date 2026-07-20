package com.github.computer114514.dispatch.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.dispatch.api.feign.TaskWayBillFeign;
import com.github.computer114514.dispatch.domain.dto.TaskWaybillDTO;
import com.github.computer114514.dispatch.service.entity.TaskWaybillEntity;
import com.github.computer114514.dispatch.service.mapper.TaskWaybillMapper;
import com.github.computer114514.driver.api.feign.TransportTaskFeign;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskWaybillImpl extends ServiceImpl<TaskWaybillMapper, TaskWaybillEntity> implements TaskWayBillFeign {
    @Resource
    private TransportTaskFeign transportTaskFeign;
    @Resource
    private TransportFeign transportFeign;
    @Override
    public void addFreight2Task(long waybillId, long taskId) {
        //校验空逻辑放到controller层吧！
        //1,检查有无这个任务号,如果没有抛异常。
        boolean hasTask=transportTaskFeign.hasTask(taskId);
        if(!hasTask){
            throw new RuntimeException("无此任务!数据异常");
        }
        //2,检查有无这个运单号,如果没有抛异常。
        boolean hasWaybill=transportFeign.has(waybillId);
        if(!hasWaybill){
            throw new RuntimeException("无此运单!数据异常");
        }
        //3,构建实体加入。
        TaskWaybillEntity taskWaybillEntity = new TaskWaybillEntity();
        taskWaybillEntity.setWaybillId(waybillId);
        taskWaybillEntity.setTaskId(taskId);
        taskWaybillEntity.setLoadTime(LocalDateTime.now());
        save(taskWaybillEntity);
    }

    @Override
    public boolean has(long taskWaybillId) {
        return lambdaQuery().eq(TaskWaybillEntity::getId, taskWaybillId).count() > 0;

    }

    @Override
    public void saveBatch(List<TaskWaybillDTO> list) {
        List<TaskWaybillEntity> taskWaybillEntityList = list.stream().map(one -> BeanUtil.copyProperties(one, TaskWaybillEntity.class)).toList();
        saveBatch(taskWaybillEntityList);
    }

    @Override
    public List<TaskWaybillDTO> getFreightListByTaskId(Long taskId) {
        //1,从taskwaybill查到waybillList
        return lambdaQuery()
                .eq(TaskWaybillEntity::getTaskId, taskId)
                .select(TaskWaybillEntity::getWaybillId)
                .list().stream().map(one->BeanUtil.copyProperties(one, TaskWaybillDTO.class)).toList();

    }
}
