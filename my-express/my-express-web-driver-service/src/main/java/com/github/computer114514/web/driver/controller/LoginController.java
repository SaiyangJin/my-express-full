package com.github.computer114514.web.driver.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BaseInfoVO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.web.driver.service.LoginService;
import com.github.computer114514.web.driver.vo.DriverBaseInfoVO;
import com.github.computer114514.web.driver.vo.DriverLoginRequestVO;
import jakarta.annotation.Resource;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/driver")
public class LoginController {
    @Resource
    private LoginService loginService;
    @PostMapping("/captcha")
    public ResponseEntity<String> getCaptcha(@RequestParam("sign") @NotBlank(message = "请在app上操作!") String sign) {
        String base64=loginService.getCaptcha(sign);
        return ResponseEntity.success(base64);
    }
    @PostMapping("/login")
    public ResponseEntity<BaseLoginVO<DriverBaseInfoVO>> login(@RequestBody DriverLoginRequestVO driverLoginRequestVO){
        BaseLoginVO<DriverBaseInfoVO> baseInfoVO =loginService.login(driverLoginRequestVO);
          return ResponseEntity.success(baseInfoVO);

    }
}
