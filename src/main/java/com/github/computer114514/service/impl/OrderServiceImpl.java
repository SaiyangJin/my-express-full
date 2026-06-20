package com.github.computer114514.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.utils.GenerateIdUtil;
import com.github.computer114514.domian.entity.CourierTaskEntity;
import com.github.computer114514.domian.entity.OrderEntity;
import com.github.computer114514.dto.MailingSaveDTO;
import com.github.computer114514.enums.CourierTaskStatusEnum;
import com.github.computer114514.enums.LoginExceptionEnum;
import com.github.computer114514.mapper.OrderMapper;
import com.github.computer114514.service.CourierTaskService;
import com.github.computer114514.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, OrderEntity> implements OrderService {
    @Resource
    private GenerateIdUtil generateIdUtil;
    @Resource
    private CourierTaskService courierTaskService;

    @Override
    @Transactional
    public ResponseEntity<Void> mailingSave(MailingSaveDTO mailingSaveDTO) {
        //下单逻辑
        //1，检查参数格式
        String itemInfo = mailingSaveDTO.getItemInfo();
        String receiverName = mailingSaveDTO.getReceiverName();
        String receiverAddress = mailingSaveDTO.getReceiverAddress();
        String receiverPhone = mailingSaveDTO.getReceiverPhone();
        String senderName = mailingSaveDTO.getSenderName();
        String senderAddress = mailingSaveDTO.getSenderAddress();
        String senderPhone = mailingSaveDTO.getSenderPhone();


        if(ObjectUtil.hasEmpty(itemInfo, receiverName, receiverAddress, receiverPhone, itemInfo, senderName, senderAddress, senderPhone)){
            return ResponseEntity.error(LoginExceptionEnum.USER_PARAM_EMPTY.getValue(), LoginExceptionEnum.USER_PARAM_EMPTY.getCode());
        }
        if(!PhoneUtil.isMobile(senderPhone)||!PhoneUtil.isMobile(receiverPhone)){
            return ResponseEntity.error(LoginExceptionEnum.PHONE_ERROR.getValue(), LoginExceptionEnum.PHONE_ERROR.getCode());
        }


        //2，构建order对象
        //运用tinyid构建id
        String id = generateIdUtil.generateOrderId();

        OrderEntity orderEntity = OrderEntity.builder().id(id).senderPhone(senderPhone).senderName(senderName).senderAddress(senderAddress)
                .receiverAddress(receiverAddress).receiverName(receiverName).receiverPhone(receiverPhone)
                .itemInfo(itemInfo).build();

        //3,存入数据库
        boolean save = save(orderEntity);
        if(!save){
            throw new RuntimeException("存入数据库失败");
        }

        //4，存入成功，给运递员分发任务
        CourierTaskEntity courierTaskEntity = CourierTaskEntity.builder()
                .address(mailingSaveDTO.getReceiverAddress())
                .status(CourierTaskStatusEnum.CREATED)
                .itemInfo(mailingSaveDTO.getItemInfo())
                .courierId(1145141919810L)
                .build();


        boolean save1 = courierTaskService.save(courierTaskEntity);
        if(!save1){
            throw new RuntimeException("任务存入数据库失败");
        }


        return ResponseEntity.success();
    }
}
