package com.github.computer114514.web.manager.controller.courier;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.web.manager.service.courier.CourierManagerService;
import com.github.computer114514.web.manager.vo.courier.CourierCreateVO;
import com.github.computer114514.web.manager.vo.courier.CourierPageVO;
import com.github.computer114514.web.manager.vo.courier.CourierUpdateVO;
import com.github.computer114514.web.manager.vo.courier.CourierVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manager/courier")
@Validated
public class CourierController {
    @Resource
    private CourierManagerService courierManagerService;
    @GetMapping("/getCourierPage")
    public ResponseEntity<BasePageVO<CourierVO>> getPage(@Valid BasePageRequestDTO basePageRequestDTO){
        BasePageVO<CourierVO> courierList = courierManagerService.getCourierList(basePageRequestDTO);
        return ResponseEntity.success(courierList);
    }
    @PostMapping("/create")
    public ResponseEntity<Void> create(@RequestBody @Valid CourierCreateVO courierCreateVO){
        //创造先判空
//        if(ObjectUtil.hasEmpty(courierCreateDTO.getAppImage(),courierCreateDTO.getName(),courierCreateDTO.getPhone(),courierCreateDTO.getOrganBid())){
//            return ResponseEntity.error("参数错误！");
//        }
        courierManagerService.create(courierCreateVO);
        return ResponseEntity.success();
//        return courierManagerService.create(courierCreateDTO)?ResponseEntity.success():ResponseEntity.error("创建失败");
    }
    @PostMapping("/update")
    public ResponseEntity<Void> update(@RequestBody @Valid CourierUpdateVO courierUpdateVO){
        //创造先判空
        courierManagerService.updateCourier(courierUpdateVO);
        return ResponseEntity.success();
    }
    @PostMapping("/delete/{id}")
    public ResponseEntity<Void> delete(@PathVariable("id") @NotNull(message = "id不能为空") Long id){
        courierManagerService.delete(id);
        //创造先判空
        return ResponseEntity.success();
    }

}
