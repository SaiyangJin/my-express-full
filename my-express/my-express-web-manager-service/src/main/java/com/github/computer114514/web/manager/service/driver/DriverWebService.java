package com.github.computer114514.web.manager.service.driver;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.web.manager.vo.driver.DriverCreateVO;
import com.github.computer114514.web.manager.vo.driver.DriverUpdateVO;
import com.github.computer114514.web.manager.vo.driver.DriverVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface DriverWebService {
    BasePageVO<DriverVO> getCourierList(@Valid BasePageRequestDTO basePageRequestDTO);

    void create(@Valid DriverCreateVO driverCreateVO);

    void updateCourier(@Valid DriverUpdateVO driverUpdateVO);

    void delete(@NotNull(message = "id不能为空") Long id);
}
