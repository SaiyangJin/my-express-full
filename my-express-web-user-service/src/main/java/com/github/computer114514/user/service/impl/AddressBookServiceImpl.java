package com.github.computer114514.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.base.api.feign.AddressBookFeign;
import com.github.computer114514.base.domain.dto.AddressBookDTO;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.user.service.AddressBookService;
import com.github.computer114514.user.vo.AddressBookVO;
import com.github.computer114514.user.vo.CreateAddressBookVO;
import com.github.computer114514.user.vo.UpdateAddressBookVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AddressBookServiceImpl implements AddressBookService {
    @Resource
    private AddressBookFeign addressBookFeign;
    @Override
    public BasePageVO<AddressBookVO> getPage(BasePageRequestDTO basePageRequestDTO) {
        BasePageVO<AddressBookDTO> basePageDTO =addressBookFeign.getPage(basePageRequestDTO);
        BasePageVO<AddressBookVO> addressBookVOBasePageVO = new BasePageVO<>();
        List<AddressBookVO> list = basePageDTO.getList().stream().map(one -> BeanUtil.copyProperties(one, AddressBookVO.class)).toList();
        addressBookVOBasePageVO.setList(list);
        addressBookVOBasePageVO.setCount((long) list.size());
        return addressBookVOBasePageVO;
    }

    @Override
    public void create(CreateAddressBookVO createAddressBookVO) {
        AddressBookDTO addressBookDTO = BeanUtil.copyProperties(createAddressBookVO, AddressBookDTO.class);
        addressBookFeign.create(addressBookDTO);
    }

    @Override
    public void update(UpdateAddressBookVO updateAddressBookVO) {
        AddressBookDTO addressBookDTO = BeanUtil.copyProperties(updateAddressBookVO, AddressBookDTO.class);

        addressBookFeign.update(addressBookDTO);
    }

    @Override
    public void delete(Long id) {
        addressBookFeign.delete(id);
    }
}
