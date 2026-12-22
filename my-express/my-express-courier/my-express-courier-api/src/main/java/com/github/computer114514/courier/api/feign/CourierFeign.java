package com.github.computer114514.courier.api.feign;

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
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "courier-service") // ⭐ 替换成你实际注册在 Nacos 上的服务名
public interface CourierFeign {

    // ==================== 快递员登录相关 ====================

    @PostMapping("/courier/login")
    CourierLoginResponseDTO login(@RequestBody CourierLoginRequestDTO courierLoginRequestDTO);

    // ==================== 快递员管理相关 ====================

    @PostMapping("/courier/page")
    BasePageDTO<CourierDTO> getCourierList(@RequestBody BasePageRequestDTO basePageRequestDTO);

    @PostMapping("/courier")
    void create(@RequestBody CourierCreateDTO courierCreateDTO);

    @PutMapping("/courier")
    void updateCourier(@RequestBody CourierUpdateDTO courierUpdateDTO);

    @GetMapping("/courier/available")
    List<CourierDTO> getAvailableCourierList();

    @GetMapping("/courier/{courierId}")
    CourierDTO getByCourierId(@PathVariable("courierId") Long courierId);

    @DeleteMapping("/courier/{id}")
    void deleteCourier(@PathVariable("id") Long id);
    

    // ==================== 快递员任务相关 ====================

    @PostMapping("/courier/task/dispatch-courier")
    void dispatchCourierTask(@RequestBody CourierTaskDTO courierTaskDTO);

    @GetMapping("/courier/task/list")
    List<CourierTaskDTO> getTaskListByQueryType(
            @RequestParam("type") Integer type,
            @RequestParam("taskType") Integer taskType);

    @GetMapping("/courier/task/{id}")
    CourierTaskDTO getTaskById(@PathVariable("id") Long id);

    @PostMapping("/courier/task/pickup")
    void pickUpAndCreateTransportInfo(@RequestBody PickUpDTO pickUpDTO);

    @PostMapping("/courier/task/send-msg")
    void sendDispatchTaskMsg(@RequestBody DispatchTaskMsgDTO dispatchTaskMsgDTO);

    @PostMapping("/courier/task/dispatch")
    CourierTaskDTO dispatch(@RequestBody DispatchDTO dispatchDTO);



}