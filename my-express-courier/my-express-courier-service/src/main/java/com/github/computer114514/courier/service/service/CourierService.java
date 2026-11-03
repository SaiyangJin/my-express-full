package com.github.computer114514.courier.service.service;

import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierDTO;
import com.github.computer114514.courier.domain.dto.login.CourierLoginRequestDTO;
import com.github.computer114514.courier.domain.dto.login.CourierLoginResponseDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierCreateDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierUpdateDTO;

import java.util.List;
public interface CourierService {
    CourierLoginResponseDTO login (CourierLoginRequestDTO courierLoginRequestDTO);

    BasePageDTO<CourierDTO> getCourierList(BasePageRequestDTO basePageRequestDTO);

    void create(CourierCreateDTO courierCreateDTO);

    void updateCourier(CourierUpdateDTO courierUpdateDTO);

    List<CourierDTO> getAvailableCourierList();

    CourierDTO getByCourierId(Long courierId);

    void deleteCourier(Long id);
    /**
     * 更新快递员状态的方法
     */
}
