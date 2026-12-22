package com.github.computer114514.web.driver.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.web.driver.service.TransportTaskService;
import com.github.computer114514.web.driver.vo.TransportTaskArriveVO;
import com.github.computer114514.web.driver.vo.TransportTaskDetailVO;
import com.github.computer114514.web.driver.vo.TransportTaskStartTransportVO;
import com.github.computer114514.web.driver.vo.TransportTaskVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/driver/task")
@Validated
public class TransportTaskController {
    @Resource
    private TransportTaskService transportTaskService;
    @GetMapping("/getPage")
    ResponseEntity<BasePageVO<TransportTaskVO>> getTransportTaskPage(
            @RequestParam("pageSize") @NotNull(message="頁面數不能爲空") Integer pageSize,
            @RequestParam("pageNum") @NotNull(message="页码不能为空") Integer pageNum,
            @RequestParam("type") @NotNull(message="请选择查询类型") Integer type
){
        BasePageVO<TransportTaskVO> page = transportTaskService.
                getTransportTaskPage(pageNum, pageSize, DriverQueryTypeEnum.getByCode(type));
        return ResponseEntity.success(page);
    }
    @GetMapping("/detail/{id}")
    ResponseEntity<TransportTaskDetailVO> getDetail(
            @PathVariable("id") @NotNull(message="id不能为空") Long taskId){
        TransportTaskDetailVO transportTaskDetailVO= transportTaskService.getTransportTaskDetail(taskId);
        return ResponseEntity.success(transportTaskDetailVO);
    }
    @PostMapping("/startTransport")
    ResponseEntity<Void> startTransport(@Valid @RequestBody TransportTaskStartTransportVO transportTaskStartTransportVO){
        transportTaskService.startTransport(transportTaskStartTransportVO);
        return ResponseEntity.success();
    }

    @PostMapping("/arrive")
    ResponseEntity<Void> arrive(@Valid @RequestBody TransportTaskArriveVO transportTaskArriveVO){
        transportTaskService.arrive(transportTaskArriveVO);
        return ResponseEntity.success();
    }

    @PostMapping("/comeBackRegistry/{id}")
    ResponseEntity<Void> comeBackRegistry(@PathVariable("id") Long taskId){
        transportTaskService.comeBackRegistry(taskId);
        return ResponseEntity.success();
    }


}
