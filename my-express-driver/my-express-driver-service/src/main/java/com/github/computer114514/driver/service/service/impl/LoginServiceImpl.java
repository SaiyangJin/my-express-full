package com.github.computer114514.driver.service.service.impl;

import com.github.computer114514.driver.api.feign.LoginFeign;

public class LoginServiceImpl implements LoginFeign {
    @Override
    public String getCaptcha(String sign) {
        return "";
    }
}
