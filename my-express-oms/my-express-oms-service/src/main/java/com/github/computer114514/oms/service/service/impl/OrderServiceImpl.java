package com.github.computer114514.oms.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.api.feign.MapFeign;
import com.github.computer114514.common.enums.LoginExceptionEnum;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.GenerateIdUtil;

import com.github.computer114514.courier.api.feign.CourierTaskFeign;
import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import com.github.computer114514.dto.AmapGeoCodeResult;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.MailingSaveDTO;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.oms.domain.enums.OrderExceptionEnum;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import com.github.computer114514.oms.service.entity.OrderEntity;
import com.github.computer114514.oms.service.mapper.OrderMapper;
import com.github.computer114514.scope.api.feign.OrganScopeFeign;
import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;

import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_ROUTE_KEY;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_EXCHANGE;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, OrderEntity> implements OrderFeign {

    @Resource
    private GenerateIdUtil generateIdUtil;
    @Resource
    private MapFeign mapFeign;
    @Resource
    private OrganScopeFeign organScopeFeign;
    @Resource
    private RabbitTemplate rabbitTemplate;
    @Resource
    private CourierTaskFeign courierTaskFeign;
    @Override
    @Transactional
    public void save(MailingSaveDTO mailingSaveDTO) {
        //下单逻辑
        //1，检查参数格式
        String itemInfo = mailingSaveDTO.getItemInfo();
        String receiverName = mailingSaveDTO.getReceiverName();
        String receiverAddress = mailingSaveDTO.getReceiverAddress();
        String receiverPhone = mailingSaveDTO.getReceiverPhone();
        String senderName = mailingSaveDTO.getSenderName();
        String senderAddress = mailingSaveDTO.getSenderAddress();
        String senderPhone = mailingSaveDTO.getSenderPhone();
        Integer weight = mailingSaveDTO.getWeight();
        Integer volume = mailingSaveDTO.getVolume();


        //检查手机号
        if(!PhoneUtil.isMobile(senderPhone)||!PhoneUtil.isMobile(receiverPhone)){
            throw new MyWebException(LoginExceptionEnum.PHONE_ERROR);
        }
        //2，构建order对象
        //运用tinyid构建id
        String id = generateIdUtil.generateOrderId();
        //3,调用amap服务返回geoRes对象、
        AmapGeoCodeResult receiverGeoResult = mapFeign.geoCode(receiverAddress);
        AmapGeoCodeResult senderGeoResult = mapFeign.geoCode(senderAddress);
        double senderLatitude = senderGeoResult.getLatitude().doubleValue();
        double senderLongitude = senderGeoResult.getLongitude().doubleValue();
        double receiverLatitude = receiverGeoResult.getLatitude().doubleValue();
        double receiverLongitude = receiverGeoResult.getLongitude().doubleValue();


        //4，构建基础字段

        OrganScopeDTO senderOrgan = organScopeFeign.getOrganByCoordinate(senderLongitude, senderLatitude);
        OrganScopeDTO receiverOrgan = organScopeFeign.getOrganByCoordinate(receiverLongitude, receiverLatitude);
        if(ObjectUtil.isEmpty(senderOrgan)){
            throw new MyWebException(OrderExceptionEnum.SENDER_NOT_SERVICE);
        }
        if(ObjectUtil.isEmpty(receiverOrgan)){
            throw new MyWebException(OrderExceptionEnum.RECEIVER_NOT_SERVICE);
        }

        OrderEntity orderEntity = OrderEntity.builder().id(id)
                .status(OrderStatusEnum.CREATED)
                .senderPhone(senderPhone)
                .senderName(senderName)
                .senderAddress(senderAddress)
                .senderOrganId(senderOrgan.getId())
                .senderProvince(senderGeoResult.getProvince())
                .senderCity(senderGeoResult.getCity())
                .senderRegion(senderGeoResult.getDistrict())
                .senderLatitude(senderLatitude)
                .senderLongitude(senderLongitude)
                .receiverOrganId(receiverOrgan.getId())
                .receiverAddress(receiverAddress)
                .receiverProvince(receiverGeoResult.getProvince())
                .receiverCity(receiverGeoResult.getCity())
                .receiverRegion(receiverGeoResult.getDistrict())
                .receiverLatitude(receiverLatitude)
                .receiverLongitude(receiverLongitude)
                .receiverName(receiverName)
                .receiverPhone(receiverPhone)
                .estimateWeight(weight)
                .estimateVolume(volume)
                .itemInfo(itemInfo).build();
        //3,存入数据库
        save(orderEntity);
        //4，存入成功，给运递员分发任务
        DispatchTaskMsgDTO dispatchTaskMsgDTO = DispatchTaskMsgDTO.builder()
                .address(senderAddress)
                .latitude(senderLatitude)
                .longitude(senderLongitude)
                .phone(senderPhone)
                .itemInfo(itemInfo)
                .name(senderName)
                .orderId(id)
                .taskType(CourierTaskTypeEnum.PICK_UP)
                .estimateWeight(weight)
                .estimateVolume(volume)
                .build();
        courierTaskFeign.sendDispatchTaskMsg(dispatchTaskMsgDTO);
        //不要判断成功与否，因为失败的话，就走全局异常处理器了。（简单场景下）
//        courierTaskService.save(courierTaskEntity);
    }

    @Override
    public void onPickUp(String orderId, Integer weight, Integer volume) {
        update(new LambdaUpdateWrapper<OrderEntity>()
                .eq(OrderEntity::getId,orderId)
                .set(OrderEntity::getStatus, OrderStatusEnum.PROCESSING.getCode())
                .set(OrderEntity::getWeight,weight)
                .set(OrderEntity::getVolume, volume));
    }

    @Override
    public void setOrderStatusList(ArrayList<String> longs, OrderStatusEnum orderStatusEnum) {
        lambdaUpdate()
                .set(OrderEntity::getStatus,orderStatusEnum)
                .in(OrderEntity::getId,longs)
                .update();
    }

    @Override
    public OrderDTO getByOrderId(String orderId) {
        return toDTO(getById(orderId)) ;
    }


    public OrderDTO toDTO(OrderEntity orderEntity){
        return BeanUtil.copyProperties(orderEntity, OrderDTO.class);
    }


}
