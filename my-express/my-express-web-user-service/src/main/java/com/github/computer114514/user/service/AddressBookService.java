package com.github.computer114514.user.service;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.user.vo.AddressBookVO;
import com.github.computer114514.user.vo.CreateAddressBookVO;
import com.github.computer114514.user.vo.UpdateAddressBookVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface AddressBookService {
    BasePageVO<AddressBookVO> getPage(@Valid BasePageRequestDTO basePageRequestDTO);

    void create(@Valid CreateAddressBookVO createAddressBookVO);

    void update(@Valid UpdateAddressBookVO updateAddressBookVO);

    void delete(@NotNull(message = "id不能为空") Long id);
}
