package com.github.computer114514.web.manager.service;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.web.manager.vo.driver.DriverVO;
import com.github.computer114514.web.manager.vo.truck.TruckCreateVO;
import com.github.computer114514.web.manager.vo.truck.TruckUpdateVO;
import com.github.computer114514.web.manager.vo.truck.TruckVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface TruckWebService {
    BasePageVO<TruckVO> getTruckPage(@Valid BasePageRequestDTO basePageRequestDTO);

    void create(@Valid TruckCreateVO driverCreateVO);

    void updateCourier(@Valid TruckUpdateVO driverUpdateVO);

    void delete(@NotNull(message = "id不能为空") Long id);

    void bindCourier2Truck(@NotNull(message="请选择卡车") Long truckId, @NotNull(message="请选择司机") Long courierId);

}
