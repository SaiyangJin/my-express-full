package com.github.computer114514.courier.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.constant.RabbitMqConstant;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.courier.api.feign.CourierTaskFeign;

import com.github.computer114514.courier.domain.dto.courier.CourierBaseInfoDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierDTO;
import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.dto.task.PickUpDTO;
import com.github.computer114514.courier.domain.dto.task.RouteMsgDTO;
import com.github.computer114514.courier.domain.enums.*;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.scope.api.feign.CourierScopeFeign;
import com.github.computer114514.scope.domain.dto.CourierScopeDTO;
import com.github.computer114514.courier.service.entity.CourierEntity;
import com.github.computer114514.courier.service.entity.CourierTaskEntity;
import com.github.computer114514.courier.service.mapper.CourierTaskMapper;
import jakarta.annotation.Resource;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.github.computer114514.common.constant.RabbitMqConstant.*;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_ROUTE_KEY;

@Service
public class CourierTaskImpl extends ServiceImpl<CourierTaskMapper, CourierTaskEntity> implements CourierTaskFeign {
    @Resource
    private CourierFeign courierFeign;
    @Resource
    private CourierScopeFeign courierScopeFeign;
    @Resource
    private HolderUtil<CourierBaseInfoDTO> holderUtil;
    @Resource
    private RabbitTemplate rabbitTemplate;
    @Override
    public void dispatchCourierTask(CourierTaskDTO courierTaskDTO) {
        //1,先找出在岗的快递员id
        LambdaQueryWrapper<CourierEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourierEntity::getCourierOnDutyEnum, CourierOnDutyEnum.ON_DUTY);
        queryWrapper.select(CourierEntity::getId);


        Set<Long> list = courierFeign.getAvailableCourierList().stream().map(CourierDTO::getId).collect(Collectors.toSet());
        //2,然后mongo查询，在岗的，在范围的列表
        List<CourierScopeDTO> courierByPoint = courierScopeFeign.
                findCourierByPoint(courierTaskDTO.getLongitude(), courierTaskDTO.getLatitude());
        //3，直接第一个在岗的分配任务得了,这是在范围的快递员列表
        Long targetCourierId=null;
        for (CourierScopeDTO courierScopeEntity : courierByPoint) {
            Long courierId = courierScopeEntity.getCourierId();
            if(list.contains(courierId)){
                //set天然支持contains方法，降低复杂度
                targetCourierId=courierScopeEntity.getCourierId();
                break;
            }
        }
        if(targetCourierId==null){
            //4,TODO 处理无目标快递员的情况，发消息人工分配。
            return;
        }
        //5，封装并保存
        CourierTaskEntity courierTaskEntity = CourierTaskEntity.builder().courierId(targetCourierId)
                .status(CourierTaskStatusEnum.PROCESSING)
                .address(courierTaskDTO.getAddress())
                .name(courierTaskDTO.getName())
                .taskType(courierTaskDTO.getTaskType())
                .phone(courierTaskDTO.getPhone())
                .itemInfo(courierTaskDTO.getItemInfo())
                .estimateVolume(courierTaskDTO.getEstimateVolume())
                .estimateWeight(courierTaskDTO.getEstimateWeight())
                .orderId(courierTaskDTO.getOrderId()).build();
        save(courierTaskEntity);
    }

    @Override
    public List<CourierTaskDTO> getTaskListByQueryType(Integer type) {

        CourierTaskQueryTypeEnum courierTaskQueryTypeEnum = CourierTaskQueryTypeEnum.getByCode(type);
        //依据type(是什么类型的任务)找到对应的枚举，清楚一点
        LambdaQueryWrapper<CourierTaskEntity> courierTaskEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();
        if(ObjectUtil.equal(courierTaskQueryTypeEnum,CourierTaskQueryTypeEnum.UNPICKED)){
            courierTaskEntityLambdaQueryWrapper.eq(CourierTaskEntity::getStatus,CourierTaskStatusEnum.PROCESSING);
        }
        if(ObjectUtil.equal(courierTaskQueryTypeEnum,CourierTaskQueryTypeEnum.PICKED)){
            courierTaskEntityLambdaQueryWrapper.eq(CourierTaskEntity::getStatus,CourierTaskStatusEnum.COMPLETED);
        }
        courierTaskEntityLambdaQueryWrapper.eq(CourierTaskEntity::getCourierId,holderUtil.get().getId());

        return list(courierTaskEntityLambdaQueryWrapper).stream()
                .map(one -> BeanUtil.copyProperties(one, CourierTaskDTO.class))
                .toList();
    }

    @Override
    public CourierTaskDTO getTaskById(Long id) {

        CourierTaskEntity courierTaskEntity = lambdaQuery().eq(CourierTaskEntity::getId, id).one();
        if(ObjectUtil.isEmpty(courierTaskEntity)){
            throw new MyWebException(CourierTaskExceptionEnum.TASK_NOT_FOUND);

        }
        //2,校验数据合理性
        Long currentCourierId = holderUtil.get().getId();
        if(ObjectUtil.notEqual(currentCourierId,courierTaskEntity.getCourierId())){
            throw new MyWebException(CourierTaskExceptionEnum.TASK_BELONG_ERROR);
        }
        return BeanUtil.copyProperties(courierTaskEntity, CourierTaskDTO.class);
    }

    @Override
    public void pickUp(PickUpDTO pickUpDTO) {
        List<String> credList = pickUpDTO.getCredList();
        Long taskId = pickUpDTO.getTaskId();
        Integer volume = pickUpDTO.getVolume();
        Integer weight = pickUpDTO.getWeight();
        //1,先校验这个任务存不存在吧
        CourierTaskEntity courierTaskEntity = this.getById(taskId);
        //2,校验任务是否已经完成，已完成就抛异常说已经完成
        if(ObjectUtil.notEqual(courierTaskEntity.getCourierId(),holderUtil.get().getId())){
            throw new MyWebException(CourierTaskExceptionEnum.TASK_BELONG_ERROR);
        }
        CourierTaskStatusEnum status = courierTaskEntity.getStatus();
        if(ObjectUtil.equal(status,CourierTaskStatusEnum.COMPLETED)){
            throw new MyWebException(CourierTaskExceptionEnum.TASK_COMPLETED);
        }
        //3,把任务设置为完成状态，并设置凭证json
        courierTaskEntity.setStatus(CourierTaskStatusEnum.COMPLETED);
        courierTaskEntity.setCredImages(JSONUtil.toJsonStr(credList));
        //4,把订单设置为已签收状态。
//        String orderId = courierTaskEntity.getOrderId();
        //5.3更新任务状态
        updateById(courierTaskEntity);

    }

    @Override
    public void sendDispatchTaskMsg(DispatchTaskMsgDTO dispatchTaskMsgDTO) {
        rabbitTemplate.convertAndSend(COURIER_TASK_EXCHANGE,COURIER_TASK_CREATE_ROUTE_KEY,dispatchTaskMsgDTO);
    }
}
