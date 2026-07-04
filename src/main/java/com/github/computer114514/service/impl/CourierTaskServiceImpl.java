package com.github.computer114514.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.domian.entity.CourierEntity;
import com.github.computer114514.domian.entity.CourierTaskEntity;
import com.github.computer114514.domian.entity.OrderEntity;
import com.github.computer114514.domian.entity.mongo.CourierScopeEntity;
import com.github.computer114514.dto.courier.CourierTaskDTO;
import com.github.computer114514.dto.courier.PickUpDTO;
import com.github.computer114514.enums.courierEnd.CourierTaskExceptionEnum;
import com.github.computer114514.enums.manager.courier.CourierOnDutyEnum;
import com.github.computer114514.enums.courierEnd.CourierTaskQueryTypeEnum;
import com.github.computer114514.enums.courierEnd.CourierTaskStatusEnum;
import com.github.computer114514.enums.courierEnd.CourierTaskTypeEnum;
import com.github.computer114514.enums.userEnd.OrderStatusEnum;
import com.github.computer114514.exception.MyWebException;
import com.github.computer114514.mapper.CourierTaskMapper;
import com.github.computer114514.service.CourierService;
import com.github.computer114514.service.CourierTaskService;
import com.github.computer114514.service.OrderService;
import com.github.computer114514.service.mongo.CourierScopeService;
import com.github.computer114514.utils.HolderUtil;
import com.github.computer114514.vo.courierEnd.CourierTaskSimpleVO;
import com.github.computer114514.vo.courierEnd.CourierTaskVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CourierTaskServiceImpl extends ServiceImpl<CourierTaskMapper, CourierTaskEntity> implements CourierTaskService {
@Resource
private HolderUtil holderUtil;
    @Resource
    private CourierService courierService;
    @Resource
    private CourierScopeService courierScopeService;
    @Resource
    private OrderService orderService;
    @Override
    public BasePageVO<CourierTaskSimpleVO> getUnPicked(@NotNull Integer type) {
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
//        if(ObjectUtil.equal(courierTaskQueryTypeEnum,CourierTaskQueryTypeEnum.ALL)){
//            courierTaskEntityLambdaQueryWrapper.eq(CourierTaskEntity::getStatus,CourierTaskStatusEnum.PROCESSING);
//        }
        List<CourierTaskSimpleVO> courierTaskVOS=list(courierTaskEntityLambdaQueryWrapper).stream().map(
                (one) -> BeanUtil.copyProperties(one, CourierTaskSimpleVO.class)
        ).toList();

        int size = courierTaskVOS.size();

        BasePageVO<CourierTaskSimpleVO> courierTaskVOBasePageVO = new BasePageVO<>();
        courierTaskVOBasePageVO.setCount(size);
        courierTaskVOBasePageVO.setList(courierTaskVOS);

        return courierTaskVOBasePageVO;
    }

    @Override
    public void dispatchCourierTask(@Valid CourierTaskDTO courierTaskDTO) {
        //1,先找出在岗的快递员id
        LambdaQueryWrapper<CourierEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(CourierEntity::getCourierOnDutyEnum, CourierOnDutyEnum.ON_DUTY);
        queryWrapper.select(CourierEntity::getId);
        Set<Long> list = courierService.list(queryWrapper).stream().map(CourierEntity::getId).collect(Collectors.toSet());
        //2,然后mongo查询，在岗的，在范围的列表
        List<CourierScopeEntity> courierByPoint = courierScopeService.findCourierByPoint(courierTaskDTO.getLongitude(), courierTaskDTO.getLatitude());
        //3，直接第一个在岗的分配任务得了,这是在范围的快递员列表
        Long targetCourierId=null;
        for (CourierScopeEntity courierScopeEntity : courierByPoint) {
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
                .taskType(CourierTaskTypeEnum.PICK_UP)
                .phone(courierTaskDTO.getPhone())
                .itemInfo(courierTaskDTO.getItemInfo())
                .orderId(courierTaskDTO.getOrderId()).build();
        save(courierTaskEntity);
    }

    @Override
    public CourierTaskVO getTaskDetail(Long id) {
        //1,获取任务
        CourierTaskEntity courierTaskEntity = lambdaQuery().eq(CourierTaskEntity::getId, id).one();
        if(ObjectUtil.isEmpty(courierTaskEntity)){
            throw new MyWebException(CourierTaskExceptionEnum.TASK_NOT_FOUND);

        }
        //2,校验数据合理性
        Long currentCourierId = holderUtil.get().getId();
        if(ObjectUtil.notEqual(currentCourierId,courierTaskEntity.getCourierId())){
            throw new MyWebException(CourierTaskExceptionEnum.TASK_BELONG_ERROR);
        }
        //3,拷贝返回
        return BeanUtil.copyProperties(courierTaskEntity, CourierTaskVO.class);
    }

    @Override
    @Transactional
    public void pickUp(PickUpDTO pickUpDTO) {
        List<String> credList = pickUpDTO.getCredList();
        Long taskId = pickUpDTO.getTaskId();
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
        String orderId = courierTaskEntity.getOrderId();
        //5,更新结束
        orderService.update(new LambdaUpdateWrapper<OrderEntity>()
                .eq(OrderEntity::getId,orderId)
                .set(OrderEntity::getStatus, OrderStatusEnum.PROCESSING.getCode()));
        updateById(courierTaskEntity);

    }


}
