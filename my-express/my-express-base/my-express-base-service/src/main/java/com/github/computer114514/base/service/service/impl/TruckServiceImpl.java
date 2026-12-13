package com.github.computer114514.base.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.base.domain.dto.TruckDTO;

import com.github.computer114514.base.domain.enums.TruckExceptionEnum;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.base.service.service.TruckService;
import com.github.computer114514.common.annoations.ReadOnly;
import com.github.computer114514.common.constant.RabbitMqConstant;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.base.service.entity.TruckEntity;
import com.github.computer114514.base.service.mapper.TruckMapper;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.rabbit.CacheRemoveMsgDTO;
import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.courier.domain.dto.courier.CourierDTO;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.BeanUtils;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

import static com.github.computer114514.common.constant.RabbitMqConstant.CACHE_REMOVE_FANOUT;
import static com.github.computer114514.common.constant.RabbitMqConstant.CUSTOMIZED_CACHE_REMOVE_FANOUT;

@RequiredArgsConstructor // 使用 Lombok 自动注入 final 字段
@Service
@Slf4j
public class TruckServiceImpl extends ServiceImpl<TruckMapper,TruckEntity>
        implements TruckService {

    private final TruckMapper truckMapper;
    @Resource
    private RabbitTemplate rabbitTemplate;

    @Resource
    private CourierFeign courierFeign;

    @Override
    public void createTruck(TruckDTO truckDTO) {
        // 1. 校验车牌号是否已存在 (排除了已逻辑删除的数据)
        checkNumberExists(truckDTO.getNumber(), null);
        // 2. DTO 转 Entity
        TruckEntity entity = new TruckEntity();
        BeanUtils.copyProperties(truckDTO, entity);
        // 注意：createTime, updateTime, isDeleted 由 MyBatis-Plus 自动填充或数据库默认值处理
        entity.setStatus(TruckStatusEnum.RELAX);
        entity.setNextOrganId(null);
        // 3. 插入数据库
        save(entity);
    }

    // 同时只有一个线程能修改车辆信息
    @Override
    @CacheEvict(cacheNames = "truck" ,key = "#truckDTO.id")
    public void updateTruck(TruckDTO truckDTO) {

        // 1. 校验车辆是否存在
        TruckEntity existEntity = truckMapper.selectById(truckDTO.getId());
        if (existEntity == null) {
            throw new MyWebException(TruckExceptionEnum.CAR_NOT_FOUND);
        }

        // 2. 校验车牌号是否与其他车辆冲突
        checkNumberExists(truckDTO.getNumber(), truckDTO.getId());

        // 3. DTO 转 Entity 并更新
        TruckEntity entity = new TruckEntity();
        BeanUtils.copyProperties(truckDTO, entity);

        CacheRemoveMsgDTO cacheRemoveMsgDTO = new CacheRemoveMsgDTO();
        cacheRemoveMsgDTO.setKey(truckDTO.getId().toString());
        cacheRemoveMsgDTO.setCacheNames("truck");

        rabbitTemplate.convertAndSend(CACHE_REMOVE_FANOUT,"", cacheRemoveMsgDTO);
        truckMapper.updateById(entity);
    }

    @Override
    @ReadOnly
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
            throw new MyWebException(TruckExceptionEnum.CAR_NOT_FOUND);
        }
    }

    @Override
    @Cacheable(cacheNames = "truck",key="#truckId")
    @ReadOnly
    public TruckDTO getByTruckId(Long truckId) {
        TruckEntity truckEntity = getById(truckId);
        if (ObjectUtil.isEmpty(truckEntity)) {
            return null;
        }
        return BeanUtil.copyProperties(truckEntity, TruckDTO.class);
    }

    @Override
    public TruckDTO getUnDispatchedTruck(Long organId) {
        //1,通过organId获取到没有删除的，空闲的卡车返回
        List<TruckEntity> truckEntityList = lambdaQuery()
                .eq(TruckEntity::getOrganId, organId)
                .eq(TruckEntity::getStatus, TruckStatusEnum.RELAX)
                .list();
        //2,如果没有返回空
        if (CollUtil.isEmpty(truckEntityList)) {
            return null;
        }
        //3,随机取一个空闲卡车
        int index = RandomUtil.randomInt(0, truckEntityList.size());
        TruckEntity truckEntity = truckEntityList.get(index);
        //4,修改卡车状态
        log.info("truckEntity: {}", truckEntity.getId());
        //如果另外的事务正在修改本卡车，本事务便失败回滚
        boolean update = lambdaUpdate().eq(TruckEntity::getId, truckEntity.getId())
                .eq(TruckEntity::getStatus, TruckStatusEnum.RELAX)
                .set(TruckEntity::getStatus, TruckStatusEnum.TRANSPORTING)
                .update();
        //如果更新失败则返回，因为你更新有可能失败，因为其他线程已经更新了，需要判断。
        if(!update){
            return null;
        }
        return BeanUtil.copyProperties(truckEntity,TruckDTO.class);
    }

    @Override
    public void bindCourier2Truck(Long truckId, Long courierId) {
        //1,逻辑第一步，教研两个参数合理性。
        TruckDTO truckDTO = getByTruckId(truckId);
        if(ObjectUtil.isEmpty(truckDTO)){
            throw new MyWebException(TruckExceptionEnum.CAR_NOT_FOUND);
        }
        CourierDTO courierDTO = courierFeign.getByCourierId(courierId);
        if(ObjectUtil.isEmpty(courierDTO)){
            throw new MyWebException(TruckExceptionEnum.COURIER_NOT_FOUND);
        }
        //2,合理那就再次校验机构是否一致
        if(!truckDTO.getOrganId().equals(courierDTO.getOrganBid())) {
            throw new MyWebException(TruckExceptionEnum.ORGAN_ID_NOT_MATCH);
        }

    }


    @Override
    @Transactional
    public void setTruckStatus(Long truckId, TruckStatusEnum truckStatusEnum) {
        lambdaUpdate().eq(TruckEntity::getId,truckId)
                .set(TruckEntity::getStatus,truckStatusEnum)
                .update();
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
            throw new MyWebException(TruckExceptionEnum.NUMBER_EXIST);
        }
    }
}