package com.github.computer114514.web.driver.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.driver.domain.dto.DriverBaseInfoDTO;
import com.github.computer114514.driver.domain.dto.DriverLoginRequestDTO;
import com.github.computer114514.driver.api.feign.DriverFeign;
import com.github.computer114514.web.driver.service.LoginService;
import com.github.computer114514.web.driver.vo.DriverBaseInfoVO;
import com.github.computer114514.web.driver.vo.DriverLoginRequestVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class LoginWebServiceImpl implements LoginService {
    @Resource
    private DriverFeign driverFeign;
    @Override
    public String getCaptcha(String sign) {
        return driverFeign.getCaptcha(sign);
    }

    @Override
    public BaseLoginVO<DriverBaseInfoVO> login(DriverLoginRequestVO driverLoginRequestVO) {
        DriverLoginRequestDTO driverLoginRequestDTO = BeanUtil.copyProperties(driverLoginRequestVO, DriverLoginRequestDTO.class);
        BaseLoginVO<DriverBaseInfoDTO> driverBaseInfoDTOBaseLoginVO =driverFeign.login(driverLoginRequestDTO);

        BaseLoginVO<DriverBaseInfoVO> baseInfoVOBaseLoginVO = new BaseLoginVO<>();
        baseInfoVOBaseLoginVO.setInfoVO(BeanUtil.copyProperties(driverBaseInfoDTOBaseLoginVO.getInfoVO(), DriverBaseInfoVO.class));
        baseInfoVOBaseLoginVO.setToken(driverBaseInfoDTOBaseLoginVO.getToken());

        return baseInfoVOBaseLoginVO;

    }
}
