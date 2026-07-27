package com.github.computer114514.user.controller;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.user.service.AddressBookService;
import com.github.computer114514.user.vo.AddressBookVO;
import com.github.computer114514.user.vo.CreateAddressBookVO;
import com.github.computer114514.user.vo.UpdateAddressBookVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/addressBook")
public class AddressBookWebController {
    @Resource
    private AddressBookService addressBookService;
    @GetMapping("/getPage")
    public ResponseEntity<BasePageVO<AddressBookVO>> getPage(@Valid BasePageRequestDTO basePageRequestDTO){
        BasePageVO<AddressBookVO> courierList = addressBookService.getPage(basePageRequestDTO);
        return ResponseEntity.success(courierList);
    }
    @PostMapping("/create")
    public ResponseEntity<Void> create(@RequestBody @Valid CreateAddressBookVO createAddressBookVO){
        addressBookService.create(createAddressBookVO);
        return ResponseEntity.success();
    }
    @PostMapping("/update")
    public ResponseEntity<Void> update(@RequestBody @Valid UpdateAddressBookVO updateAddressBookVO){
        addressBookService.update(updateAddressBookVO);
        return ResponseEntity.success();
    }
    @PostMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") @NotNull(message = "id不能为空") Long id){
        addressBookService.delete(id);
        //创造先判空
        return ResponseEntity.success();
    }
}
