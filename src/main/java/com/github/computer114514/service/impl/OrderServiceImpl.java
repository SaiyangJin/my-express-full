package com.github.computer114514.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.utils.GenerateIdUtil;
import com.github.computer114514.domian.entity.CourierTaskEntity;
import com.github.computer114514.domian.entity.OrderEntity;
import com.github.computer114514.dto.AMap.AmapGeoCodeResult;
import com.github.computer114514.dto.MailingSaveDTO;
import com.github.computer114514.dto.courier.CourierTaskDTO;
import com.github.computer114514.dto.manager.organ.OrganDTO;
import com.github.computer114514.enums.courierEnd.CourierTaskStatusEnum;
import com.github.computer114514.enums.LoginExceptionEnum;
import com.github.computer114514.enums.mongo.OrganScopeException;
import com.github.computer114514.enums.userEnd.OrderExceptionEnum;
import com.github.computer114514.enums.userEnd.OrderStatusEnum;
import com.github.computer114514.exception.MyWebException;
import com.github.computer114514.mapper.OrderMapper;
import com.github.computer114514.service.AMapService;
import com.github.computer114514.service.CourierTaskService;
import com.github.computer114514.service.OrderService;
import com.github.computer114514.service.mongo.OrganScopeService;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, OrderEntity> implements OrderService {
    @Resource
    private GenerateIdUtil generateIdUtil;
    @Resource
    @Lazy
    private CourierTaskService courierTaskService;
    @Resource
    private AMapService aMapService;
    @Resource
    private OrganScopeService organScopeService;

    @Override
    @Transactional
    public void mailingSave(MailingSaveDTO mailingSaveDTO) {
        //下单逻辑
        //1，检查参数格式
        String itemInfo = mailingSaveDTO.getItemInfo();
        String receiverName = mailingSaveDTO.getReceiverName();
        String receiverAddress = mailingSaveDTO.getReceiverAddress();
        String receiverPhone = mailingSaveDTO.getReceiverPhone();
        String senderName = mailingSaveDTO.getSenderName();
        String senderAddress = mailingSaveDTO.getSenderAddress();
        String senderPhone = mailingSaveDTO.getSenderPhone();


        //检查手机号
        if(!PhoneUtil.isMobile(senderPhone)||!PhoneUtil.isMobile(receiverPhone)){
            throw new MyWebException(LoginExceptionEnum.PHONE_ERROR);
        }
        //2，构建order对象
        //运用tinyid构建id
        String id = generateIdUtil.generateOrderId();
        //3,调用amap服务返回geoRes对象、
        AmapGeoCodeResult receiverGeoResult = aMapService.geoCode(receiverAddress);
        AmapGeoCodeResult senderGeoResult = aMapService.geoCode(senderAddress);
        double senderLatitude = senderGeoResult.getLatitude().doubleValue();
        double senderLongitude = senderGeoResult.getLongitude().doubleValue();
        double receiverLatitude = receiverGeoResult.getLatitude().doubleValue();
        double receiverLongitude = receiverGeoResult.getLongitude().doubleValue();



        //4，构建基础字段

        OrganDTO senderOrgan = organScopeService.getOrganByCoordinate(senderLongitude, senderLatitude);
        OrganDTO receiverOrgan = organScopeService.getOrganByCoordinate(receiverLongitude, receiverLatitude);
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
                .itemInfo(itemInfo).build();
        //3,存入数据库
        save(orderEntity);
        //4，存入成功，给运递员分发任务
//        CourierTaskEntity courierTaskEntity = CourierTaskEntity.builder()
//                .address(mailingSaveDTO.getReceiverAddress())
//                .status(CourierTaskStatusEnum.CREATED)
//                .itemInfo(mailingSaveDTO.getItemInfo())
//                .courierId(1145141919810L)
//                .build();
        CourierTaskDTO courierTaskDTO = CourierTaskDTO.builder()
                .address(senderAddress)
                .latitude(senderLatitude)
                .longitude(senderLongitude)
                .phone(senderPhone)
                .itemInfo(itemInfo)
                .name(senderName)
                .orderId(id).build();
        courierTaskService.dispatchCourierTask(courierTaskDTO);
        //不要判断成功与否，因为失败的话，就走全局异常处理器了。（简单场景下）
//        courierTaskService.save(courierTaskEntity);

    }
}
