package com.github.computer114514.base.api.feign;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.base.domain.dto.AddressBookDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;

public interface AddressBookFeign  {
    BasePageVO<AddressBookDTO> getPage(BasePageRequestDTO basePageRequestDTO);

    void create(AddressBookDTO addressBookDTO);

    void update(AddressBookDTO addressBookDTO);

    void delete(Long id);
}
