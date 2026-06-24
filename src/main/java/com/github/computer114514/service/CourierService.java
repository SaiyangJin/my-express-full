package com.github.computer114514.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.domian.entity.CourierEntity;
import com.github.computer114514.dto.courier.CourierLoginDTO;
import com.github.computer114514.vo.courierEnd.CourierBaseLoginVO;

public interface CourierService extends IService<CourierEntity> {
    ResponseEntity<CourierBaseLoginVO> login(CourierLoginDTO courierEntity);
}
