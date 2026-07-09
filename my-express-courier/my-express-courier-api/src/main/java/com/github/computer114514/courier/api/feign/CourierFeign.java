package com.github.computer114514.courier.api.feign;

import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.courier.domain.dto.*;
import com.github.computer114514.courier.domain.dto.save.CourierCreateDTO;
import com.github.computer114514.courier.domain.dto.save.CourierUpdateDTO;
import org.springframework.stereotype.Component;

import java.util.List;
public interface CourierFeign {
    CourierLoginResponseDTO login (CourierLoginRequestDTO courierLoginRequestDTO);

    BasePageDTO<CourierDTO> getCourierList(BasePageRequestDTO basePageRequestDTO);

    void create(CourierCreateDTO courierCreateDTO);

    void updateCourier(CourierUpdateDTO courierUpdateDTO);

    List<CourierDTO> getAvailableCourierList();

    CourierDTO getByCourierId(Long courierId);

    void deleteCourier(Long id);
}
