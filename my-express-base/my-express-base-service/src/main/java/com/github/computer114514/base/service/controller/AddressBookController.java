package com.github.computer114514.base.service.controller;

import com.github.computer114514.base.domain.dto.AddressBookDTO;
import com.github.computer114514.base.service.service.AddressBookService; // 假设你已经有这个 Service
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController // ⭐ 必须加，否则不会返回 JSON
@RequestMapping("/base/addressBook")
@Validated // ⭐ 触发简单参数的校验
public class AddressBookController {
    @Resource
    private AddressBookService addressBookService; // 注入你的 Service

    @PostMapping("/page")
    public BasePageVO<AddressBookDTO> getPage(@RequestBody BasePageRequestDTO basePageRequestDTO) {
        return addressBookService.getPage(basePageRequestDTO);
    }

    @PostMapping("/create")
    public void create(@RequestBody @Valid AddressBookDTO addressBookDTO) {
        addressBookService.create(addressBookDTO);
    }

    @PostMapping("/update")
    public void update(@RequestBody @Valid AddressBookDTO addressBookDTO) {
        addressBookService.update(addressBookDTO);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") @NotNull(message = "id不能为空") Long id) {
        addressBookService.delete(id);
    }
}