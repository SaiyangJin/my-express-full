package com.github.computer114514.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.domian.entity.OrderEntity;
import com.github.computer114514.dto.MailingSaveDTO;

public interface OrderService extends IService<OrderEntity> {

    ResponseEntity<Void> mailingSave(MailingSaveDTO mailingSaveDTO);

}
