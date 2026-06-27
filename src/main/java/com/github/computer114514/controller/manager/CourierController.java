package com.github.computer114514.controller.manager;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.dto.manager.courier.CourierCreateDTO;
import com.github.computer114514.dto.manager.courier.CourierPageDTO;
import com.github.computer114514.dto.manager.courier.CourierUpdateDTO;
import com.github.computer114514.service.CourierService;
import com.github.computer114514.service.manager.courier.CourierManagerService;
import com.github.computer114514.vo.manager.courier.CourierVO;
import jakarta.annotation.Resource;
import lombok.NonNull;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manager/courier")
public class CourierController {
    @Resource
    private CourierManagerService courierManagerService;
    @GetMapping("/getCourierPage")
    public ResponseEntity<BasePageVO<CourierVO>> getPage( CourierPageDTO courierPageDTO){
        BasePageVO<CourierVO> courierList = courierManagerService.getCourierList(courierPageDTO);
        return ResponseEntity.success(courierList);
    }
    @PostMapping("/create")
    public ResponseEntity<Void> create(@RequestBody CourierCreateDTO courierCreateDTO){
        //创造先判空
//        if(ObjectUtil.hasEmpty(courierCreateDTO.getAppImage(),courierCreateDTO.getName(),courierCreateDTO.getPhone(),courierCreateDTO.getOrganBid())){
//            return ResponseEntity.error("参数错误！");
//        }
        return courierManagerService.create(courierCreateDTO)?ResponseEntity.success():ResponseEntity.error("创建失败");
    }
    @PostMapping("/update")
    public ResponseEntity<Void> update(@RequestBody CourierUpdateDTO courierUpdateDTO){
        //创造先判空
        return courierManagerService.updateCourier(courierUpdateDTO)?ResponseEntity.success():ResponseEntity.error("创建失败");
    }
    @PostMapping("/delete/{id}")
    public ResponseEntity<Void> update(@PathVariable("id") @NonNull Long id){
        //创造先判空
        return courierManagerService.removeById(id)?ResponseEntity.success():ResponseEntity.error("删除失败");
    }

}
