package com.github.computer114514.web.driver.service;

import com.github.computer114514.common.vo.BaseInfoVO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.web.driver.vo.DriverBaseInfoVO;
import com.github.computer114514.web.driver.vo.DriverLoginRequestVO;
import jakarta.validation.constraints.NotBlank;

public interface LoginService {
    String getCaptcha(@NotBlank(message = "请在浏览器操作!") String sign);

    BaseLoginVO<DriverBaseInfoVO> login(DriverLoginRequestVO driverLoginRequestVO);
}
