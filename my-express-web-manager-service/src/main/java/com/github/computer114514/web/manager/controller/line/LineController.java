//package com.github.computer114514.web.manager.controller.line;
//
//import com.github.computer114514.common.dto.BasePageRequestDTO;
//import com.github.computer114514.common.entity.ResponseEntity;
//import com.github.computer114514.common.vo.BasePageVO;
//import com.github.computer114514.web.manager.service.courier.CourierManagerService;
//import com.github.computer114514.web.manager.service.line.LineService;
//import com.github.computer114514.web.manager.vo.courier.CourierCreateVO;
//import com.github.computer114514.web.manager.vo.courier.CourierUpdateVO;
//import com.github.computer114514.web.manager.vo.courier.CourierVO;
//import jakarta.annotation.Resource;
//import jakarta.validation.Valid;
//import jakarta.validation.constraints.NotNull;
//import org.springframework.validation.annotation.Validated;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/manager/line")
//@Validated
//public class LineController {
//    @Resource
//    private LineService lineService;
//    @GetMapping("/getLinePage")
//    public ResponseEntity<BasePageVO<CourierVO>> getPage(@Valid BasePageRequestDTO basePageRequestDTO){
//        BasePageVO<CourierVO> courierList = lineService.getLinePageList(basePageRequestDTO);
//        return ResponseEntity.success(courierList);
//    }
//    @PostMapping("/create")
//    public ResponseEntity<Void> create(@RequestBody @Valid CourierCreateVO courierCreateVO){
//        //创造先判空
////        if(ObjectUtil.hasEmpty(courierCreateDTO.getAppImage(),courierCreateDTO.getName(),courierCreateDTO.getPhone(),courierCreateDTO.getOrganBid())){
////            return ResponseEntity.error("参数错误！");
////        }
//        lineService.create(courierCreateVO);
//        return ResponseEntity.success();
////        return courierManagerService.create(courierCreateDTO)?ResponseEntity.success():ResponseEntity.error("创建失败");
//    }
//    @PostMapping("/update")
//    public ResponseEntity<Void> update(@RequestBody @Valid CourierUpdateVO courierUpdateVO){
//        //创造先判空
//        lineService.updateCourier(courierUpdateVO);
//        return ResponseEntity.success();
//    }
//    @PostMapping("/delete/{id}")
//    public ResponseEntity<Void> delete(@PathVariable("id") @NotNull(message = "id不能为空") Long id){
//        lineService.delete(id);
//        //创造先判空
//        return ResponseEntity.success();
//    }
//}
