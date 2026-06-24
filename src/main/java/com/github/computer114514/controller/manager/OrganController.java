package com.github.computer114514.controller.manager;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.TreeVO;
import com.github.computer114514.domian.entity.node.BaseNodeEntity;
import com.github.computer114514.dto.manager.organ.OrganDTO;
import com.github.computer114514.service.manager.OrganService;
import com.github.computer114514.service.neo4j.IService;
import com.github.computer114514.utils.OrganUtil;
import com.github.computer114514.vo.manager.organ.OrganTypeVO;
import jakarta.annotation.Resource;
import org.apache.coyote.Response;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/organ")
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
    public ResponseEntity<OrganDTO> getOrganById(@PathVariable("id") Long id){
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
    public ResponseEntity<Void> create(@RequestBody OrganDTO organDTO){
        try {
            organService.create(organDTO);
        } catch (Exception e) {
            return ResponseEntity.error(e.getMessage());
        }
        return ResponseEntity.success();
    }
    @PostMapping("/update")
    public ResponseEntity<Void> update(@RequestBody OrganDTO organDTO){
        //根据organDTO找到属于这个的bean来操作。
        try {
            organService.update(organDTO);
        } catch (Exception e) {
            return ResponseEntity.error(e.getMessage());
        }
        return ResponseEntity.success();
    }
    @PostMapping("/delete/{bid}")
    public ResponseEntity<Void> delete(@PathVariable Long bid){
        boolean delete = organService.delete(bid);
        if(delete){
            return ResponseEntity.success();
        }
        return ResponseEntity.error("删除失败");
    }
}
