package com.github.computer114514.driver.api.feign;

public interface LoginFeign {
    String getCaptcha(String sign);
}
