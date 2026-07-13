package com.github.computer114514.web.driver.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.CircleCaptcha;
import cn.hutool.http.HttpUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class LoginServiceImpl implements LoginService{
    @Resource

    @Override
    public String getCaptcha(String sign) {
        CircleCaptcha circleCaptcha = CaptchaUtil.createCircleCaptcha(200, 100);
        return circleCaptcha.getImageBase64();
    }
}
