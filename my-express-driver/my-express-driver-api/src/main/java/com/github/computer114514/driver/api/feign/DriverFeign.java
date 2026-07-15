package com.github.computer114514.driver.api.feign;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.domain.dto.*;

import java.util.List;

public interface DriverFeign{

    void create(DriverCreateDTO driverCreateDTO);

    void update(DriverUpdateDTO driverCreateDTO);

    void delete(Long id);

    List<DriverDTO> getList(BasePageRequestDTO basePageRequestDTO);

    String getCaptcha(String sign);

    BaseLoginVO<DriverBaseInfoDTO> login(DriverLoginRequestDTO driverLoginRequestDTO);
}
