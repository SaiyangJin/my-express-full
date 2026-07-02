package com.github.computer114514.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.domian.entity.CourierTaskEntity;
import com.github.computer114514.dto.courier.CourierTaskDTO;
import com.github.computer114514.enums.courierEnd.CourierTaskQueryTypeEnum;
import com.github.computer114514.vo.courierEnd.CourierTaskVO;
import jakarta.validation.constraints.NotNull;

public interface CourierTaskService extends IService<CourierTaskEntity> {
    BasePageVO<CourierTaskVO> getUnPicked(Long id,  Integer type);

    /**
     * 调度分配给快递员任务
     * @Params
     */
    void dispatchCourierTask(CourierTaskDTO courierTaskDTO);

//
}
