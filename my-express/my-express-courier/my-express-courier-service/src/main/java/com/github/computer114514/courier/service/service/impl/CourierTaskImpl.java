package com.github.computer114514.courier.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.constant.OutboxConstant;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.entity.OutboxEntity;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.mapper.OutboxMapper;
import com.github.computer114514.common.service.OutboxService;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.courier.service.service.CourierService;
import com.github.computer114514.courier.service.service.CourierTaskService;

import com.github.computer114514.courier.domain.dto.courier.CourierDTO;
import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.dto.task.PickUpDTO;
import com.github.computer114514.courier.domain.enums.*;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.oms.domain.dto.OrderPickedUpUpdateMsg;
import com.github.computer114514.scope.api.feign.ScopeFeign;
import com.github.computer114514.courier.service.entity.CourierEntity;
import com.github.computer114514.courier.service.entity.CourierTaskEntity;
import com.github.computer114514.courier.service.mapper.CourierTaskMapper;
import com.github.computer114514.scope.domain.dto.CourierScopeQueryDTO;
import com.github.computer114514.transport.domain.dto.RouteMsgDTO;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static com.github.computer114514.common.constant.RabbitMqConstant.*;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_ROUTE_KEY;

@Service
@Slf4j
@RequiredArgsConstructor
public class CourierTaskImpl extends ServiceImpl<CourierTaskMapper, CourierTaskEntity>
        implements CourierTaskService {
    private final ScopeFeign scopeFeign;
    private final HolderUtil<BaseInfoDTO> holderUtil;
    private final OrderFeign orderFeign;
    private final CourierService courierService;
    private final OutboxService outboxService;

    @Override
    public void dispatchCourierTask(CourierTaskDTO courierTaskDTO) {
        //1,先找出在岗的快递员id
        LambdaQueryWrapper<CourierEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourierEntity::getCourierOnDutyEnum, CourierOnDutyEnum.ON_DUTY);
        queryWrapper.select(CourierEntity::getId);

        Set<Long> list = courierService.getAvailableCourierList().stream().map(CourierDTO::getId).collect(Collectors.toSet());
        //2,然后mongo查询，在岗的，在范围的列表
        List<CourierScopeQueryDTO> courierByPoint = scopeFeign.
                findCourierByPoint(courierTaskDTO.getLongitude(), courierTaskDTO.getLatitude());
        //3，直接第一个在岗的分配任务得了,这是在范围的快递员列表
        Long targetCourierId=null;
        for (CourierScopeQueryDTO courierScopeQueryDTO : courierByPoint) {
            Long courierId = courierScopeQueryDTO.getCourierId();
            if(list.contains(courierId)){
                //set天然支持contains方法，降低复杂度
                targetCourierId=courierScopeQueryDTO.getCourierId();
                break;
            }
        }
        if(targetCourierId==null){
            //4,TODO 处理无目标快递员的情况，发消息人工分配。
            return;
        }
        //5,幂等，检查有没有对应任务了

        boolean exists=hasTask(courierTaskDTO.getOrderId(), courierTaskDTO.getTaskType());
        if (exists) {
            return; // 重复消息，直接 ack
        }
        //6，封装并保存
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
        try {
            save(courierTaskEntity);
        } catch (DuplicateKeyException e) {
            // 并发下 hasTask 可能同时通过，唯一键 (order_id, task_type) 兜底
            log.info("重复派单消息，已忽略，orderId={}, taskType={}",
                    courierTaskDTO.getOrderId(), courierTaskDTO.getTaskType());
        }
        //7,更新运递员状态，我去我没做

    }

    @Override
    public List<CourierTaskDTO> getTaskListByQueryType(Integer type, @NotNull Integer taskType) {

        CourierTaskQueryTypeEnum courierTaskQueryTypeEnum = CourierTaskQueryTypeEnum.getByCode(type);

        CourierTaskTypeEnum courierTaskTypeEnum = CourierTaskTypeEnum.getByCode(taskType);
        if(ObjectUtil.hasEmpty(courierTaskTypeEnum,courierTaskQueryTypeEnum)){
            throw new MyWebException(CourierTaskExceptionEnum.QUERY_PARAMS_ERROR);
        }
        //依据type(是什么类型的任务)找到对应的枚举，清楚一点
        LambdaQueryWrapper<CourierTaskEntity> courierTaskEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();

        courierTaskEntityLambdaQueryWrapper.eq(CourierTaskEntity::getTaskType,courierTaskTypeEnum);
        if(ObjectUtil.equal(courierTaskQueryTypeEnum,CourierTaskQueryTypeEnum.UNPICKED)){
            courierTaskEntityLambdaQueryWrapper.eq(CourierTaskEntity::getStatus,CourierTaskStatusEnum.PROCESSING);
        }
        if(ObjectUtil.equal(courierTaskQueryTypeEnum,CourierTaskQueryTypeEnum.PICKED)){
            courierTaskEntityLambdaQueryWrapper.eq(CourierTaskEntity::getStatus,CourierTaskStatusEnum.COMPLETED);
        }
        courierTaskEntityLambdaQueryWrapper.eq(CourierTaskEntity::getCourierId,holderUtil.getId());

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

    /**
     * 这个方法做了幂等处理（防重试、并发）
     */
    @Override
    @Transactional
    public void pickUpAndCreateTransportInfo(PickUpDTO pickUpDTO) {
        //0,处理DTO数据
        List<String> credList = pickUpDTO.getCredList();
        Long taskId = pickUpDTO.getTaskId();

        //1,任务必须存在
        CourierTaskEntity courierTaskEntity = this.getById(taskId);
        if (ObjectUtil.isEmpty(courierTaskEntity)) {
            throw new MyWebException(CourierTaskExceptionEnum.TASK_NOT_FOUND);
        }

        //2,校验归属
        if (ObjectUtil.notEqual(courierTaskEntity.getCourierId(), holderUtil.get().getId())) {
            throw new MyWebException(CourierTaskExceptionEnum.TASK_BELONG_ERROR);
        }

        //3,完成取件任务（CAS：只有 PROCESSING 才允许改成 COMPLETED，防并发重复）
        boolean updated = lambdaUpdate()
                .eq(CourierTaskEntity::getId, taskId)
                .eq(CourierTaskEntity::getStatus, CourierTaskStatusEnum.PROCESSING)
                .set(CourierTaskEntity::getStatus, CourierTaskStatusEnum.COMPLETED)
                .set(CourierTaskEntity::getCredImages, JSONUtil.toJsonStr(credList))
                .update();
        //多次操作不会反复更改数据
        if (!updated) {
            //影响 0 行：已经被并发请求完成（或状态异常），再检查一次状态，给友好提示
            CourierTaskEntity latest = this.getById(taskId);
            if (ObjectUtil.isEmpty(latest)) {
                throw new MyWebException(CourierTaskExceptionEnum.TASK_NOT_FOUND);
            }
            if (ObjectUtil.equal(latest.getStatus(), CourierTaskStatusEnum.COMPLETED)) {
                throw new MyWebException(CourierTaskExceptionEnum.TASK_COMPLETED);
            }
            throw new MyException("任务状态异常, taskId=" + taskId);
        }
        log.info("快递员完成取件,取件任务号是{},重量{},体积{}",  taskId, pickUpDTO.getWeight(), pickUpDTO.getVolume());

        //5,获取对应的任务信息，获取订单号
        String orderId = getTaskById(taskId).getOrderId();
        OrderDTO orderDTO = orderFeign.getByOrderId(orderId);

        //6,更新订单状态，记录OutBox
        OrderPickedUpUpdateMsg orderPickedUpUpdateMsg = new OrderPickedUpUpdateMsg(orderId, pickUpDTO.getWeight(), pickUpDTO.getVolume());
        outboxService.save(OutboxConstant.BIZ_PICK_UP_UPDATE_ORDER_STATUS + ":" + orderId,
                ORDER_DIRECT, ORDER_PICK_UP_UPDATE_ROUTE_KEY, orderPickedUpUpdateMsg);

        //7,接着，发消息来创建转运相关信息（路线规划+运单生成），也是OutBox
        RouteMsgDTO routeMsgDTO = new RouteMsgDTO();
        routeMsgDTO.setStartId(orderDTO.getSenderOrganId());
        routeMsgDTO.setEndId(orderDTO.getReceiverOrganId());
        routeMsgDTO.setOrderId(orderId);
        outboxService.save(OutboxConstant.BIZ_PICK_UP_CREATE_ROUTE_AND_WAYBILL + ":" + orderId,
                TRANSPORT_DIRECT, TRANSPORT_INFO_CREATE_ROUTE_KEY, routeMsgDTO);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sendDispatchTaskMsg(DispatchTaskMsgDTO dispatchTaskMsgDTO) {
        //不再直接发 MQ：写入 outbox 表，由 base-service 的 OutboxRelay 可靠投递，
        //即使暂时发送失败也会自动重试，避免消息丢失
        String bizId = OutboxConstant.BIZ_SEND_DISPATCH_TASK + ":" + dispatchTaskMsgDTO.getOrderId()
                + ":" + dispatchTaskMsgDTO.getTaskType();
        outboxService.save(bizId, COURIER_TASK_DIRECT, COURIER_TASK_CREATE_ROUTE_KEY, dispatchTaskMsgDTO);
    }


    @Override
    public CourierTaskDTO dispatchLocal(DispatchDTO dispatchDTO) {
        //只更新本地 courier_task 状态；订单状态更新由 CourierTaskFlowService 编排
        Long taskId = dispatchDTO.getTaskId();
        CourierTaskDTO courierTaskDTO= getTaskById(taskId);
        if(ObjectUtil.isEmpty(courierTaskDTO)){
            throw new MyWebException(CourierTaskExceptionEnum.TASK_NOT_FOUND);
        }
        setCourierTaskStatus(taskId,CourierTaskStatusEnum.COMPLETED);
        return courierTaskDTO;
    }

    @Override
    public boolean hasTask(String orderId, CourierTaskTypeEnum taskType) {
        return this.lambdaQuery()
                .eq(CourierTaskEntity::getOrderId, orderId)
                .eq(CourierTaskEntity::getTaskType, taskType)
                .exists();
    }

    private void setCourierTaskStatus(@NotNull Long taskId,@NotNull CourierTaskStatusEnum courierTaskStatusEnum) {
        lambdaUpdate().eq(CourierTaskEntity::getId,taskId)
                .set(CourierTaskEntity::getStatus,courierTaskStatusEnum).update();
    }
}
