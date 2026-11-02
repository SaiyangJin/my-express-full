package com.github.computer114514.organ.service.controller;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.domain.dto.BaseNodeDTO;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.dto.OrganTypeDTO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import com.github.computer114514.organ.service.service.OrganService;
import com.github.computer114514.organ.service.service.TransportLineService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // ⭐ 必须加！否则不会返回 JSON
@RequestMapping("/organ")
@Validated // ⭐ 触发简单参数的校验
public class OrganController {

    @Resource
    private OrganService organService;

    @Resource
    private TransportLineService transportLineService;

    // ==================== 机构管理相关 ====================

    @GetMapping("/tree")
    public List<BaseNodeDTO> getAllOrgan() {
        return organService.getAllOrgan();
    }

    @GetMapping("/{id}")
    public OrganDTO getById(@PathVariable("id") @NotNull(message = "机构ID不能为空") Long id) {
        return organService.getById(id);
    }

    @GetMapping("/type")
    public List<OrganTypeDTO> getOrganType() {
        return organService.getOrganType();
    }

    @PostMapping
    public void create(@RequestBody @Valid OrganDTO organDTO) {
        organService.create(organDTO);
    }

    @PutMapping
    public void update(@RequestBody @Valid OrganDTO organDTO) {
        organService.update(organDTO);
    }

    @DeleteMapping("/{id}")
    public void delete(@PathVariable("id") @NotNull(message = "机构ID不能为空") Long id) {
        organService.delete(id);
    }

    @GetMapping("/coordinate")
    public OrganDTO getByCoordinate(
            @RequestParam("x") double x,
            @RequestParam("y") double y) {
        return organService.getByCoordinate(x, y);
    }

    // ==================== 运输线管理相关 ====================

    @PostMapping("/line")
    public void createLine(@RequestBody @Valid TransportLineDTO transportLineDTO) {
        transportLineService.createLine(transportLineDTO);
    }

    @PutMapping("/line")
    public void updateLine(@RequestBody @Valid TransportLineDTO transportLineDTO) {
        transportLineService.updateLine(transportLineDTO);
    }

    @DeleteMapping("/line/{firstBid}/{secondBid}")
    public void deleteLine(
            @PathVariable("firstBid") @NotNull(message = "起始机构ID不能为空") Long firstBid,
            @PathVariable("secondBid") @NotNull(message = "目的机构ID不能为空") Long secondBid) {
        transportLineService.deleteLine(firstBid, secondBid);
    }

    @PostMapping("/line/page")
    public BasePageVO<TransportLineDTO> getPageLine(@RequestBody @Valid BasePageRequestDTO basePageRequestDTO) {
        return transportLineService.getPageLine(basePageRequestDTO);
    }

    @GetMapping("/line/has")
    public Boolean hasLine(
            @RequestParam("firstBid") @NotNull(message = "起始机构ID不能为空") Long firstBid,
            @RequestParam("secondBid") @NotNull(message = "目的机构ID不能为空") Long secondBid) {
        return transportLineService.hasLine(firstBid, secondBid);
    }

    @GetMapping("/line/one")
    public TransportLineDTO getOneLine(
            @RequestParam("firstBid") @NotNull(message = "起始机构ID不能为空") Long firstBid,
            @RequestParam("secondBid") @NotNull(message = "目的机构ID不能为空") Long secondBid) {
        return transportLineService.getOneLine(firstBid, secondBid);
    }
    @GetMapping("/list")
    List<OrganDTO> getListByIds(@RequestParam("ids") List<Long> ids){
        return organService.getListByIds(ids);
    }

}