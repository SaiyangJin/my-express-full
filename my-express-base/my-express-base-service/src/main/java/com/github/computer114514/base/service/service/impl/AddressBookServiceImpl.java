package com.github.computer114514.base.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.base.domain.dto.AddressBookDTO;
import com.github.computer114514.base.domain.enums.AddressBookExceptionEnum;
import com.github.computer114514.base.service.entity.AddressBookEntity;
import com.github.computer114514.base.service.mapper.AddressBookMapper;
import com.github.computer114514.base.service.service.AddressBookService;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.user.api.feign.UserFeign;
import com.github.computer114514.user.domain.dto.UserBaseInfoDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class AddressBookServiceImpl extends ServiceImpl<AddressBookMapper, AddressBookEntity>
        implements AddressBookService {
    @Resource
    private UserFeign userFeign;
    @Resource
    private HolderUtil<BaseInfoDTO> holderUtil;
    @Override
    public BasePageVO<AddressBookDTO> getPage(BasePageRequestDTO basePageRequestDTO) {
        Page<AddressBookEntity> addressBookEntityPage = new Page<>(basePageRequestDTO.getPageNum(), basePageRequestDTO.getPageSize());
        BaseInfoDTO userBaseInfoDTO = holderUtil.get();

        //========================关键不同需要按照默认和时间排序========================
        LambdaQueryWrapper<AddressBookEntity> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(AddressBookEntity::getIsDefault);
        queryWrapper.orderByAsc(AddressBookEntity::getUpdateTime);
        queryWrapper.eq(AddressBookEntity::getUserId,userBaseInfoDTO.getId());



        Page<AddressBookEntity> page = page(addressBookEntityPage, queryWrapper);

        int temp=0;

        BasePageVO<AddressBookDTO> addressBookDTOBasePageVO = new BasePageVO<>();
        addressBookDTOBasePageVO
                .setList(page.getRecords().stream().map(one-> BeanUtil.copyProperties(one, AddressBookDTO.class)).toList());
        addressBookDTOBasePageVO.setCount(page.getTotal());
        return addressBookDTOBasePageVO;
    }

    @Override
    public void create(AddressBookDTO addressBookDTO) {
        //得检查检查你的逻辑
        Long userId = addressBookDTO.getUserId();

        Integer isDefault = addressBookDTO.getIsDefault();
        if(isDefault!=0&&isDefault!=1){
            throw new MyWebException(AddressBookExceptionEnum.IS_DEFAULT_ERROR);
        }
        UserBaseInfoDTO userDTO=userFeign.getByUserId(userId);
        if(ObjectUtil.isEmpty(userDTO)){
            throw new MyWebException(AddressBookExceptionEnum.USER_NOT_FOUND);
        }
        AddressBookEntity addressBookEntity = BeanUtil.copyProperties(addressBookDTO, AddressBookEntity.class);
        addressBookEntity.setCreateTime(LocalDateTime.now());
        addressBookEntity.setUpdateTime(LocalDateTime.now());
        //清楚以前的默认地址
        if(isDefault==1){
            clearDefaultAddress(userId);
        }
        save(addressBookEntity);
    }

    @Override
    public void update(AddressBookDTO addressBookDTO) {
        Long id = addressBookDTO.getId();
        Integer isDefault = addressBookDTO.getIsDefault();
        Long userId = addressBookDTO.getUserId();
        boolean exists = exists(new LambdaUpdateWrapper<AddressBookEntity>().eq(AddressBookEntity::getId, id));
        if(!exists){
            throw new MyWebException(AddressBookExceptionEnum.ADDRESS_BOOK_NOT_FOUND);
        }
        AddressBookEntity addressBookEntity = BeanUtil.copyProperties(addressBookDTO, AddressBookEntity.class);
        addressBookEntity.setCreateTime(LocalDateTime.now());
        addressBookEntity.setUpdateTime(LocalDateTime.now());
        //清楚以前的默认地址
        clearDefaultAddress(addressBookDTO.getUserId());
        if(isDefault==1){
            clearDefaultAddress(userId);
        }
        updateById(addressBookEntity);
    }


    @Override
    public void delete(Long id) {
        boolean exists = exists(new LambdaUpdateWrapper<AddressBookEntity>().eq(AddressBookEntity::getId, id));
        if(!exists){
            throw new MyWebException(AddressBookExceptionEnum.ADDRESS_BOOK_NOT_FOUND);
        }
        removeById(id);
    }

    private void clearDefaultAddress(Long userId) {
        lambdaUpdate().eq(AddressBookEntity::getUserId,userId)
                .set(AddressBookEntity::getIsDefault,0).update();
    }
}
