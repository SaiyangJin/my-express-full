package com.github.computer114514.web.driver.controller;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.driver.domain.enums.DriverExceptionEnum;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.web.driver.service.TransportTaskService;
import com.github.computer114514.web.driver.vo.TransportTaskDetailVO;
import com.github.computer114514.web.driver.vo.TransportTaskVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.junit.jupiter.params.shadow.com.univocity.parsers.annotations.Validate;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/driver/task")
@Validated
public class TaskController {
    @Resource
    private TransportTaskService transportTaskService;
    @GetMapping("/getPage")
    ResponseEntity<BasePageVO<TransportTaskVO>> getPage(
            @RequestParam("pageSize") @NotNull(message="頁面數不能爲空") Integer pageSize,
            @RequestParam("pageNum") @NotNull(message="页码不能为空") Integer pageNum,
            @RequestParam("type") @NotNull(message="请选择查询类型") Integer type){
        BasePageVO<TransportTaskVO> page = transportTaskService.getPage(pageNum, pageSize, DriverQueryTypeEnum.getByCode(type));
        return ResponseEntity.success(page);
    }
    @GetMapping("/detail/{id}")
    ResponseEntity<TransportTaskDetailVO> getDetail(
            @PathVariable("id") @NotNull(message="id不能为空") Long taskId){
        TransportTaskDetailVO transportTaskDetailVO= transportTaskService.getTransportTaskDetail(taskId);
        return ResponseEntity.success(transportTaskDetailVO);
    }
}
