package com.github.computer114514.user.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.user.vo.MailingSaveVO;

public interface OrderService  {

    void mailingSave(MailingSaveVO mailingSaveVO);

}
