package com.github.computer114514.base.service.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.base.api.feign.TruckFeign;
import com.github.computer114514.base.domain.dto.TruckDTO;

import com.github.computer114514.base.domain.enums.TruckExceptionEnum;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.base.service.entity.TruckEntity;
import com.github.computer114514.base.service.mapper.TruckMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@RequiredArgsConstructor // 使用 Lombok 自动注入 final 字段
@Service
public class TruckServiceImpl extends ServiceImpl<TruckMapper,TruckEntity> implements TruckFeign {

    private final TruckMapper truckMapper;

    @Override
    public void createTruck(TruckDTO truckDTO) {
        // 1. 校验车牌号是否已存在 (排除了已逻辑删除的数据)
        checkNumberExists(truckDTO.getNumber(), null);

        // 2. DTO 转 Entity
        TruckEntity entity = new TruckEntity();
        BeanUtils.copyProperties(truckDTO, entity);
        // 注意：createTime, updateTime, isDeleted 由 MyBatis-Plus 自动填充或数据库默认值处理

        // 3. 插入数据库
        save(entity);
    }

    @Override
    public void updateTruck(TruckDTO truckDTO) {

        // 1. 校验车辆是否存在
        TruckEntity existEntity = truckMapper.selectById(truckDTO.getId());
        if (existEntity == null) {
            throw new MyException(TruckExceptionEnum.CAR_NOT_FOUND);
        }

        // 2. 校验车牌号是否与其他车辆冲突
        checkNumberExists(truckDTO.getNumber(), truckDTO.getId());

        // 3. DTO 转 Entity 并更新
        TruckEntity entity = new TruckEntity();
        BeanUtils.copyProperties(truckDTO, entity);
        truckMapper.updateById(entity);
    }

    @Override
    public BasePageDTO<TruckDTO> getTruck(BasePageRequestDTO requestDTO) {
        // 1. 构建 MyBatis-Plus 分页对象 (默认按创建时间倒序)
        Page<TruckEntity> page = new Page<>(requestDTO.getPageNum(), requestDTO.getPageSize());
        
        // 2. 构建查询条件 (这里演示按车牌号模糊查询，如果没有传则查全部)
        LambdaQueryWrapper<TruckEntity> wrapper = new LambdaQueryWrapper<>();
        // 假设你的 BasePageRequestDTO 里以后加了 keyword 字段，可以这样写：
        // wrapper.like(StringUtils.hasText(requestDTO.getKeyword()), TruckEntity::getNumber, requestDTO.getKeyword());
        wrapper.orderByDesc(TruckEntity::getCreateTime);

        // 3. 执行分页查询
        Page<TruckEntity> entityPage = truckMapper.selectPage(page, wrapper);

        // 4. Entity 列表转 DTO 列表 (使用 Stream 流式处理，非常简洁)
        List<TruckDTO> dtoList = entityPage.getRecords().stream()
                .map(entity -> {
                    TruckDTO dto = new TruckDTO();
                    BeanUtils.copyProperties(entity, dto);
                    return dto;
                })
                .collect(Collectors.toList());

        // 5. 封装返回结果
        return new BasePageDTO<>((long) dtoList.size(),dtoList);
    }

    @Override
    public void deleteTruck(Long id) {
        // 因为 Entity 里加了 @TableLogic，这里会自动执行 UPDATE 逻辑删除，而不是 DELETE
        int rows = truckMapper.deleteById(id);
        if (rows == 0) {
            throw new MyException(TruckExceptionEnum.CAR_NOT_FOUND);
        }
    }

    /**
     * 私有方法：校验车牌号唯一性
     * @param number 车牌号
     * @param excludeId 需要排除的车辆ID（更新时使用，新增时传 null）
     */
    private void checkNumberExists(String number, Long excludeId) {
        if (!StringUtils.hasText(number)) {
            return; // 如果没传车牌号，不校验（交由数据库 NOT NULL 约束拦截）
        }

        LambdaQueryWrapper<TruckEntity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TruckEntity::getNumber, number);
        // 如果是更新操作，排除自己
        if (excludeId != null) {
            wrapper.ne(TruckEntity::getId, excludeId);
        }

        Long count = truckMapper.selectCount(wrapper);
        if (count > 0) {
            throw new MyException(TruckExceptionEnum.NUMBER_EXIST);
        }
    }
}