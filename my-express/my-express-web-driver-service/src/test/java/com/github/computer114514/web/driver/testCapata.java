package com.github.computer114514.web.driver;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.CircleCaptcha;
import org.junit.jupiter.api.Test;

public class testCapata {
    @Test
    public void testCircleCaptcha(){
        CircleCaptcha circleCaptcha = CaptchaUtil.createCircleCaptcha(300, 150);
        circleCaptcha.write("D:\\develop\\c.png");
    }
}
