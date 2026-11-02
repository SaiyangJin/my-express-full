package com.github.computer114514.organ.api.feign;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.domain.dto.BaseNodeDTO;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.dto.OrganTypeDTO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "organ-service") // ⭐ 替换成你实际注册在 Nacos 上的服务名
public interface OrganFeign {
    // ==================== 机构管理相关 ====================

    /**
     * 获得机构树
     */
    @GetMapping("/organ/tree")
    List<BaseNodeDTO> getAllOrgan();

    /**
     * 根据 ID 查询机构
     */
    @GetMapping("/organ/{id}")
    OrganDTO getById(@PathVariable("id") Long id);

    /**
     * 获取机构类型列表
     */
    @GetMapping("/organ/type")
    List<OrganTypeDTO> getOrganType();

    @PostMapping("/organ")
    void create(@RequestBody OrganDTO organDTO);

    @PutMapping("/organ")
    void update(@RequestBody OrganDTO organDTO);

    @DeleteMapping("/organ/{id}")
    void delete(@PathVariable("id") Long id);

    /**
     * 根据经纬度坐标获取最近的机构
     */
    @GetMapping("/organ/coordinate")
    OrganDTO getByCoordinate(
            @RequestParam("x") double x,
            @RequestParam("y") double y);

    // ==================== 运输线管理相关 ====================

    @PostMapping("/organ/line")
    void createLine(@RequestBody TransportLineDTO transportLineDTO);

    @PutMapping("/organ/line")
    void updateLine(@RequestBody TransportLineDTO transportLineDTO);

    @DeleteMapping("/organ/line/{firstBid}/{secondBid}")
    void deleteLine(
            @PathVariable("firstBid") Long firstBid,
            @PathVariable("secondBid") Long secondBid);

    @PostMapping("/organ/line/page")
    BasePageVO<TransportLineDTO> getPageLine(@RequestBody BasePageRequestDTO basePageRequestDTO);

    @GetMapping("/organ/line/has")
    Boolean hasLine(
            @RequestParam("firstBid") Long firstBid,
            @RequestParam("secondBid") Long secondBid);

    @GetMapping("/organ/line/one")
    TransportLineDTO getOneLine(
            @RequestParam("firstBid") Long firstBid,
            @RequestParam("secondBid") Long secondBid);

    /**
     * 根据机构id列表获取对应DTO
     */
    @GetMapping("/organ/list")
    List<OrganDTO> getListByIds(@RequestParam("ids") List<Long> ids);

}