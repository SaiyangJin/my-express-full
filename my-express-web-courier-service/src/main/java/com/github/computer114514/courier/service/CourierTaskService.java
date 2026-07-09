package com.github.computer114514.courier.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.vo.BasePageVO;


import com.github.computer114514.courier.vo.CourierTaskDispatchVO;
import com.github.computer114514.courier.vo.CourierTaskSimpleVO;
import com.github.computer114514.courier.vo.CourierTaskVO;
import com.github.computer114514.courier.vo.PickUpVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface CourierTaskService  {
    BasePageVO<CourierTaskSimpleVO> getUnPicked(Integer type);
    /**
     * 调度分配给快递员任务
     * @Params
     */
    void dispatchCourierTask(CourierTaskDispatchVO courierTaskDispatchVO);

    CourierTaskVO getTaskDetail(@NotNull(message="任务id不能为空!") Long id);

    void pickUp(@Valid PickUpVO pickUpVO);

//
}
