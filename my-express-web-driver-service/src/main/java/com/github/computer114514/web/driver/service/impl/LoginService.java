package com.github.computer114514.web.driver.service.impl;

import jakarta.validation.constraints.NotBlank;

public interface LoginService {
    String getCaptcha(@NotBlank(message = "请在浏览器操作!") String sign);
}
