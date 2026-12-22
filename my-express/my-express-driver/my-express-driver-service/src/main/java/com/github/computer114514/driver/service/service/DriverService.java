package com.github.computer114514.driver.service.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.driver.domain.dto.*;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.driver.service.entity.DriverEntity;
import org.springframework.stereotype.Service;

import java.util.List;

public interface DriverService extends IService<DriverEntity> {

    void create(DriverCreateDTO driverCreateDTO);

    void update(DriverUpdateDTO driverCreateDTO);

    void delete(Long id);

    BasePageDTO<DriverDTO> getList(BasePageRequestDTO basePageRequestDTO);

    String getCaptcha(String sign);

    BaseLoginVO<DriverBaseInfoDTO> login(DriverLoginRequestDTO driverLoginRequestDTO);



    /**
     * 获取当前机构空闲的司机列表
     * @param organId
     * @return
     */
    List<Long> getRelaxDriverList(Long organId);

    void setDriverStatus(Long driverId,DriverStatusEnum driverStatusEnum);

    /**
     * 乐观锁实现获取空闲的司机
     * @return
     */
    Long getRelaxestDriver(Long startOrganId);

    DriverDTO getDriverById(Long driverId);
}
