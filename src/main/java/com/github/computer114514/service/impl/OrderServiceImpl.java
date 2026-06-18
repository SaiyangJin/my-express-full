package com.github.computer114514.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.utils.GenerateIdUtil;
import com.github.computer114514.domian.entity.OrderEntity;
import com.github.computer114514.dto.MailingSaveDTO;
import com.github.computer114514.enums.ExceptionEnum;
import com.github.computer114514.enums.UserExceptionEnum;
import com.github.computer114514.mapper.OrderMapper;
import com.github.computer114514.service.OrderService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class OrderServiceImpl extends ServiceImpl<OrderMapper, OrderEntity> implements OrderService {
    @Resource
    private GenerateIdUtil generateIdUtil;

    @Override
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
            return ResponseEntity.error(ExceptionEnum.USER_PARAM_EMPTY.getMsg(),ExceptionEnum.USER_PARAM_EMPTY.getCode());
        }
        if(!PhoneUtil.isMobile(senderPhone)||!PhoneUtil.isMobile(receiverPhone)){
            return ResponseEntity.error(ExceptionEnum.PHONE_ERROR.getMsg(),ExceptionEnum.PHONE_ERROR.getCode());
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
        return ResponseEntity.success();
    }
}
