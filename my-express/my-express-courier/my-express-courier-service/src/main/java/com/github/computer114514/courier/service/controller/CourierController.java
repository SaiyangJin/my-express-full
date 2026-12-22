package com.github.computer114514.courier.service.controller;

import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierCreateDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierUpdateDTO;
import com.github.computer114514.courier.domain.dto.login.CourierLoginRequestDTO;
import com.github.computer114514.courier.domain.dto.login.CourierLoginResponseDTO;
import com.github.computer114514.courier.domain.dto.task.CourierTaskDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.dto.task.PickUpDTO;
import com.github.computer114514.courier.service.service.CourierService;
import com.github.computer114514.courier.service.service.CourierTaskFlowService;
import com.github.computer114514.courier.service.service.CourierTaskService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController // ⭐ 必须加
@RequestMapping("/courier")
@Validated // ⭐ 触发简单参数的校验
public class CourierController {

    @Resource
    private CourierTaskService courierTaskService;

    @Resource
    private CourierTaskFlowService courierTaskFlowService;

    @Resource
    private CourierService courierService;

    // ==================== 快递员登录相关 ====================

    @PostMapping("/login")
    public CourierLoginResponseDTO login(@RequestBody @Valid CourierLoginRequestDTO courierLoginRequestDTO) {
        return courierService.login(courierLoginRequestDTO);
    }

    // ==================== 快递员管理相关 ====================

    @PostMapping("/page")
    public BasePageDTO<CourierDTO> getCourierList(@RequestBody @Valid BasePageRequestDTO basePageRequestDTO) {
        return courierService.getCourierList(basePageRequestDTO);
    }

    @PostMapping
    public void create(@RequestBody @Valid CourierCreateDTO courierCreateDTO) {
        courierService.create(courierCreateDTO);
    }

    @PutMapping
    public void updateCourier(@RequestBody @Valid CourierUpdateDTO courierUpdateDTO) {
        courierService.updateCourier(courierUpdateDTO);
    }

    @GetMapping("/available")
    public List<CourierDTO> getAvailableCourierList() {
        return courierService.getAvailableCourierList();
    }

    @GetMapping("/{courierId}")
    public CourierDTO getByCourierId(@PathVariable("courierId") @NotNull(message = "快递员ID不能为空") Long courierId) {
        return courierService.getByCourierId(courierId);
    }

    @DeleteMapping("/{id}")
    public void deleteCourier(@PathVariable("id") @NotNull(message = "id不能为空") Long id) {
        courierService.deleteCourier(id);
    }

    // ==================== 快递员任务相关 ====================

    @PostMapping("/task/dispatch-courier")
    public void dispatchCourierTask(@RequestBody @Valid CourierTaskDTO courierTaskDTO) {
        courierTaskService.dispatchCourierTask(courierTaskDTO);
    }

    @GetMapping("/task/list")
    public  List<CourierTaskDTO> getTaskListByQueryType(
            @RequestParam("type") @NotNull(message = "查询类型不能为空") Integer type,
            @RequestParam("taskType") @NotNull(message = "任务类型不能为空") Integer taskType) {
        return courierTaskService.getTaskListByQueryType(type, taskType);
    }

    @GetMapping("/task/{id}")
    public CourierTaskDTO getTaskById(@PathVariable("id") @NotNull(message = "任务ID不能为空") Long id) {
        return courierTaskService.getTaskById(id);
    }

    @PostMapping("/task/pickup")
    public void pickUpAndCreateTransportInfo(@RequestBody @Valid PickUpDTO pickUpDTO) {
        courierTaskService.pickUpAndCreateTransportInfo(pickUpDTO);
    }

    @PostMapping("/task/send-msg")
    public void sendDispatchTaskMsg(@RequestBody @Valid DispatchTaskMsgDTO dispatchTaskMsgDTO) {
        courierTaskService.sendDispatchTaskMsg(dispatchTaskMsgDTO);
    }

    @PostMapping("/task/dispatch")
    public CourierTaskDTO dispatch(@RequestBody @Valid DispatchDTO dispatchDTO) {
        return courierTaskFlowService.dispatch(dispatchDTO);
    }
}