package com.github.computer114514.web.driver.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.web.driver.service.impl.LoginService;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/driver")
public class LoginController {
    @Resource
    private LoginService loginService;
    @PostMapping("/captcha")
    public ResponseEntity<String> getCaptcha(@RequestParam("sign") @NotBlank(message = "请在浏览器操作!") String sign) {
        String base64=loginService.getCaptcha(sign);
        return ResponseEntity.success(base64);
    }

}
