package com.github.computer114514.courier.service;

import com.github.computer114514.common.vo.BasePageVO;


import com.github.computer114514.courier.vo.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface CourierTaskService  {
    BasePageVO<CourierTaskSimpleVO> getUnPicked(Integer type, @NotNull Integer taskType);
    /**
     * 调度分配给快递员任务
     * @Params
     */
    void dispatchCourierTask(CourierTaskDispatchVO courierTaskDispatchVO);

    CourierTaskVO getTaskDetail(@NotNull(message="任务id不能为空!") Long id);

    void pickUp(@Valid PickUpVO pickUpVO);

    /**
     * 快递员派件咯,任务就这样完成了
     */
    void dispatch(@Valid DispatchVO dispatchVO);

//
}
