package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.Wrapper;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;
import com.github.computer114514.transport.service.entity.TaskWaybillEntity;
import com.github.computer114514.transport.service.mapper.TaskWaybillMapper;
import com.github.computer114514.transport.service.service.TaskWayBillService;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskWaybillImpl extends ServiceImpl<TaskWaybillMapper, TaskWaybillEntity> implements TaskWayBillService {
    @Resource
    private WayBillService wayBillService;
    @Resource
    private TaskWaybillMapper taskWaybillMapper;

    @Override
    public void addFreight2Task(long waybillId, long taskId) {
        //校验空逻辑放到controller层吧！
        //1,检查有无这个任务号,如果没有抛异常。

        //🚨循环依赖
//        boolean hasTask=transportTaskFeign.hasTask(taskId);
//        if(!hasTask){
//            throw new RuntimeException("无此任务!数据异常");
//        }
        //2,检查有无这个运单号,如果没有抛异常。
        boolean hasWaybill=wayBillService.has(waybillId);
        if(!hasWaybill){
            throw new MyException("无此运单!数据异常");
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
    @Transactional(transactionManager = "dataSourceTransactionManager", rollbackFor = Exception.class)
    public void saveBatch(List<TaskWaybillDTO> list) {
        List<TaskWaybillEntity> taskWaybillEntityList = list.stream().map(one -> BeanUtil.copyProperties(one, TaskWaybillEntity.class)).toList();
        taskWaybillMapper.saveBatchOld(taskWaybillEntityList);
    }

    @Override
    @Cacheable(cacheNames = "freightsByTaskId",key="#taskId")
    public List<TaskWaybillDTO> getFreightListByTaskId(Long taskId) {
        //1,从taskwaybill查到waybillList
        return lambdaQuery()
                .eq(TaskWaybillEntity::getTaskId, taskId)
                .select(TaskWaybillEntity::getWaybillId)
                .list().stream().map(one->BeanUtil.copyProperties(one, TaskWaybillDTO.class)).toList();
    }

    @Override
    public void removeTaskWaybillByTaskId(Long taskId) {
        LambdaQueryWrapper<TaskWaybillEntity> eq = Wrappers.<TaskWaybillEntity>lambdaQuery().eq(TaskWaybillEntity::getTaskId, taskId);
        taskWaybillMapper.delete(eq);
    }
}
