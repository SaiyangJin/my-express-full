package com.github.computer114514.web.manager.controller.line;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import com.github.computer114514.web.manager.service.line.LineService;
import com.github.computer114514.web.manager.vo.line.TransportLineShowVO;
import com.github.computer114514.web.manager.vo.line.TransportLineVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/manager/line")
@Validated
public class LineController {
    @Resource
    private LineService lineService;
    @GetMapping("/getLinePage")
    public ResponseEntity<BasePageVO<TransportLineShowVO>> getPage(
            @Valid BasePageRequestDTO basePageRequestDTO){
        BasePageVO<TransportLineShowVO> transportLineDTOBasePageVO = lineService.getLinePageList(basePageRequestDTO);
        return ResponseEntity.success(transportLineDTOBasePageVO);
    }
    @PostMapping("/create")
    public ResponseEntity<Void> create(@RequestBody @Valid TransportLineVO transportLineVO){
        lineService.create(transportLineVO);
        return ResponseEntity.success();
    }
    @PostMapping("/update")
    public ResponseEntity<Void> update(@RequestBody @Valid TransportLineVO transportLineVO){
        //创造先判空
        lineService.updateCourier(transportLineVO);
        return ResponseEntity.success();
    }
    @PostMapping("/delete")
    public ResponseEntity<Void> delete(@NotNull(message = "机构数据异常") @RequestParam("firstBid") Long firstBid
            ,@NotNull(message = "机构数据异常") @RequestParam("secondBid") Long secondBid){
        lineService.delete( firstBid,  secondBid);
        return ResponseEntity.success();
    }
}
