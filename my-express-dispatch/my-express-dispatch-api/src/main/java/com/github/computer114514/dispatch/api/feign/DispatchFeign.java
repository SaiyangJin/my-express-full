package com.github.computer114514.dispatch.api.feign;
import com.github.computer114514.driver.domain.dto.DriverDTO;
public interface DispatchFeign {
    DriverDTO getRelaxestDriver(Long organId);
}
