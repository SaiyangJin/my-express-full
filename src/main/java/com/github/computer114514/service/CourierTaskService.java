package com.github.computer114514.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.domian.entity.CourierTaskEntity;
import com.github.computer114514.vo.courierEnd.CourierTaskVO;

public interface CourierTaskService extends IService<CourierTaskEntity> {
    ResponseEntity<BasePageVO<CourierTaskVO>> getUnPicked(Long id, Integer type);

//
}
