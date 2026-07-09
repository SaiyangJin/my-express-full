package com.github.computer114514.courier.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.courier.api.feign.CourierTaskFeign;
import com.github.computer114514.courier.domain.dto.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.PickUpDTO;
import com.github.computer114514.courier.domain.enums.CourierTaskExceptionEnum;
import com.github.computer114514.courier.domain.enums.CourierTaskStatusEnum;
import com.github.computer114514.courier.service.CourierTaskService;
import com.github.computer114514.courier.vo.CourierTaskDispatchVO;
import com.github.computer114514.courier.vo.CourierTaskSimpleVO;
import com.github.computer114514.courier.vo.CourierTaskVO;
import com.github.computer114514.courier.vo.PickUpVO;
import com.github.computer114514.oms.api.feign.OrderFeign;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class CourierTaskWebServiceImpl  implements CourierTaskService {
    @Resource
    private CourierTaskFeign courierTaskFeign;
    @Resource
    private OrderFeign orderFeign;
    @Override
    public BasePageVO<CourierTaskSimpleVO> getUnPicked(@NotNull Integer type) {
        List<CourierTaskDTO> courierCreateTaskDTOS = courierTaskFeign.getTaskListByQueryType(type);



        List<CourierTaskSimpleVO> courierTaskVOS= courierCreateTaskDTOS.stream().map(
                (one) -> BeanUtil.copyProperties(one, CourierTaskSimpleVO.class)
        ).toList();

        int size = courierTaskVOS.size();

        BasePageVO<CourierTaskSimpleVO> courierTaskVOBasePageVO = new BasePageVO<>();
        courierTaskVOBasePageVO.setCount(size);
        courierTaskVOBasePageVO.setList(courierTaskVOS);

        return courierTaskVOBasePageVO;
    }

    @Override
    public void dispatchCourierTask(@Valid CourierTaskDispatchVO courierTaskDispatchVO) {
        //1,先找出在岗的快递员id
        CourierTaskDTO courierCreateTaskDTO = BeanUtil.copyProperties(courierTaskDispatchVO, CourierTaskDTO.class);
        courierTaskFeign.dispatchCourierTask(courierCreateTaskDTO);
    }

    @Override
    public CourierTaskVO getTaskDetail(Long id) {
        //1,获取任务
        CourierTaskDTO courierTaskDTO = courierTaskFeign.getTaskById(id);
        //2,拷贝返回
        return BeanUtil.copyProperties(courierTaskDTO, CourierTaskVO.class);
    }

    @Override
    @Transactional
    public void pickUp(PickUpVO pickUpVO) {
        PickUpDTO pickUpDTO = BeanUtil.copyProperties(pickUpVO, PickUpDTO.class);
        //1,快递员取件成功
        courierTaskFeign.pickUp(pickUpDTO);
        //2,获取对应的订单信息
        CourierTaskDTO courierTaskDTO = courierTaskFeign.getTaskById(pickUpVO.getTaskId());
        //3,订单状态设置
        orderFeign.onPickUp(courierTaskDTO.getOrderId());
    }
}
