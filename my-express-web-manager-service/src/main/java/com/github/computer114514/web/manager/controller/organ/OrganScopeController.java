package com.github.computer114514.web.manager.controller.organ;

import com.github.computer114514.common.entity.ResponseEntity;

import com.github.computer114514.web.manager.service.organ.OrganScopeService;
import com.github.computer114514.web.manager.vo.mongo.OrganScopeVO;
import com.github.computer114514.web.manager.vo.organ.OrganVO;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manager/organScope")
@Validated
public class OrganScopeController {
    @Resource
    private OrganScopeService organScopeService;

    @GetMapping("/{id}")
    public ResponseEntity<OrganScopeVO> getOrganScope(@PathVariable("id") @NotNull(message = "id不能为空") Long id){
        OrganScopeVO organScopeVO=organScopeService.getOrganScope(id);
        return ResponseEntity.success(organScopeVO);
    }

    @PostMapping("/save")
    public ResponseEntity<Void> updateOrganScope(@RequestBody OrganScopeVO organScopeVO){
        organScopeService.save(organScopeVO);
        return ResponseEntity.success();
    }

    @PostMapping("/{id}")
    public ResponseEntity<Void> deleteOrganScope(@PathVariable("id") @NotNull(message = "id不能为空") Long id){
        organScopeService.deleteOrganScope(id);
        return ResponseEntity.success();
    }
}
