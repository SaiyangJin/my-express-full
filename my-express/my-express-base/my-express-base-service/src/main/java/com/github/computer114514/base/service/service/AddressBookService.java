package com.github.computer114514.base.service.service;

import com.github.computer114514.base.domain.dto.AddressBookDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;

public interface AddressBookService {
    BasePageVO<AddressBookDTO> getPage(BasePageRequestDTO basePageRequestDTO);

    /**
     * 创建地址簿
     */
    void create(AddressBookDTO addressBookDTO);

    void update(AddressBookDTO addressBookDTO);

    void delete(Long id);
}
