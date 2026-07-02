package com.github.computer114514.controller.manager;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.TreeVO;
import com.github.computer114514.dto.manager.organ.OrganDTO;
import com.github.computer114514.service.manager.organ.OrganService;
import com.github.computer114514.vo.manager.organ.OrganTypeVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.NonNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/manager/organ")
@Validated
public class OrganController {
//    @Resource
//    private AuthService authService;
    @Resource
    private OrganService organService;

    @GetMapping("/tree")
    public ResponseEntity<List<TreeVO>> getOrganTree(){
        List<TreeVO> organTree = organService.getOrganTree();
        return ResponseEntity.success(organTree);
    }
    @GetMapping("/{id}")
    public ResponseEntity<OrganDTO> getOrganById(@PathVariable("id") @NotNull(message = "id不能为空") Long id){
        OrganDTO organVO=organService.getById(id);
        return ResponseEntity.success(organVO);
    }
    @GetMapping("/organType")
    public ResponseEntity<List<OrganTypeVO>> getOrganType(){
        List<OrganTypeVO> organTypeVOList= organService.getOrganType();
        return ResponseEntity.success(organTypeVOList);
    }
    //创建or更新接口，更新这个dto。。
    @PostMapping("/create")
    public ResponseEntity<Void> create(@RequestBody @Valid OrganDTO organDTO){
        organService.create(organDTO);
        return ResponseEntity.success();
    }
    @PostMapping("/update")
    public ResponseEntity<Void> update(@RequestBody @Valid OrganDTO organDTO){
        //根据organDTO找到属于这个的bean来操作。
        organService.update(organDTO);
        return ResponseEntity.success();
    }
    @PostMapping("/delete/{bid}")
    public ResponseEntity<Void> delete(@PathVariable @NotNull(message = "bid不能为空") Long bid){
        organService.delete(bid);
        return ResponseEntity.success();
    }
}
