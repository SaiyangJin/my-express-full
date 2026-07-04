package com.github.computer114514.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.domian.entity.CourierTaskEntity;
import com.github.computer114514.dto.courier.CourierTaskDTO;
import com.github.computer114514.dto.courier.PickUpDTO;
import com.github.computer114514.vo.courierEnd.CourierTaskSimpleVO;
import com.github.computer114514.vo.courierEnd.CourierTaskVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface CourierTaskService extends IService<CourierTaskEntity> {
    BasePageVO<CourierTaskSimpleVO> getUnPicked(Integer type);

    /**
     * 调度分配给快递员任务
     * @Params
     */
    void dispatchCourierTask(CourierTaskDTO courierTaskDTO);

    CourierTaskVO getTaskDetail(@NotNull(message="任务id不能为空!") Long id);

    void pickUp(@Valid PickUpDTO pickUpDTO);

//
}
