package com.github.computer114514.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.domian.entity.CourierTaskEntity;
import com.github.computer114514.enums.CourierTaskStatusEnum;
import com.github.computer114514.enums.CourierTaskTypeEnum;
import com.github.computer114514.mapper.CourierTaskMapper;
import com.github.computer114514.service.CourierTaskService;
import com.github.computer114514.vo.courier.CourierTaskVO;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourierTaskServiceImpl extends ServiceImpl<CourierTaskMapper, CourierTaskEntity> implements CourierTaskService {

    @Override
    public ResponseEntity<BasePageVO<CourierTaskVO>> getUnPicked(Long id, Integer type) {
        CourierTaskTypeEnum courierTaskTypeEnum = CourierTaskTypeEnum.getByCode(type);

        List<CourierTaskVO> courierTaskVOS = lambdaQuery().eq(CourierTaskEntity::getCourierId, id)
                .eq(ObjectUtil.notEqual(courierTaskTypeEnum,CourierTaskTypeEnum.ALL)&&ObjectUtil.equal(courierTaskTypeEnum,CourierTaskTypeEnum.PICKED),CourierTaskEntity::getStatus,CourierTaskTypeEnum.PICKED)
                .eq(ObjectUtil.notEqual(courierTaskTypeEnum,CourierTaskTypeEnum.ALL)&&ObjectUtil.equal(courierTaskTypeEnum,CourierTaskTypeEnum.UNPICKED),CourierTaskEntity::getStatus,CourierTaskTypeEnum.UNPICKED)
                .list().stream().map(
                (one) -> BeanUtil.copyProperties(one, CourierTaskVO.class)
        ).toList();

        int size = courierTaskVOS.size();

        BasePageVO<CourierTaskVO> courierTaskVOBasePageVO = new BasePageVO<>();
        courierTaskVOBasePageVO.setCount(size);
        courierTaskVOBasePageVO.setList(courierTaskVOS);

        return ResponseEntity.success(courierTaskVOBasePageVO);
    }

//    @Override
//    public ResponseEntity<BasePageVO<CourierTaskVO>> getPicked(Long id) {
//        List<CourierTaskVO> courierTaskVOS = lambdaQuery().eq(CourierTaskEntity::getCourierId, id)
//                .eq(CourierTaskEntity::getStatus, CourierTaskStatusEnum.PICKED_UP).list().stream().map(
//                        (one) -> BeanUtil.copyProperties(one, CourierTaskVO.class)
//                ).toList();
//
//        int size = courierTaskVOS.size();
//
//        BasePageVO<CourierTaskVO> courierTaskVOBasePageVO = new BasePageVO<>();
//        courierTaskVOBasePageVO.setCount(size);
//        courierTaskVOBasePageVO.setList(courierTaskVOS);
//
//        return ResponseEntity.success(courierTaskVOBasePageVO);
//    }
//
//    @Override
//    public ResponseEntity<BasePageVO<CourierTaskVO>> getAll(Long id) {
//        List<CourierTaskVO> courierTaskVOS = lambdaQuery().eq(CourierTaskEntity::getCourierId, id)
//                .list().stream().map(
//                        (one) -> BeanUtil.copyProperties(one, CourierTaskVO.class)
//                ).toList();
//
//        int size = courierTaskVOS.size();
//
//        BasePageVO<CourierTaskVO> courierTaskVOBasePageVO = new BasePageVO<>();
//        courierTaskVOBasePageVO.setCount(size);
//        courierTaskVOBasePageVO.setList(courierTaskVOS);
//
//        return ResponseEntity.success(courierTaskVOBasePageVO);
//    }
}
