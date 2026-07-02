package com.github.computer114514.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.domian.entity.CourierTaskEntity;
import com.github.computer114514.dto.courier.CourierTaskDTO;
import com.github.computer114514.vo.courierEnd.CourierTaskVO;

public interface CourierTaskService extends IService<CourierTaskEntity> {
    BasePageVO<CourierTaskVO> getUnPicked(Integer type);

    /**
     * 调度分配给快递员任务
     * @Params
     */
    void dispatchCourierTask(CourierTaskDTO courierTaskDTO);

//
}
