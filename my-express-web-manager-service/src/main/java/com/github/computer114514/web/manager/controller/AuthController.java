package com.github.computer114514.web.manager.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BaseInfoVO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.web.manager.service.AuthService;
import com.github.computer114514.web.manager.vo.AdminLoginRequestVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/manager")
@Validated
public class AuthController {
    @Resource
    private AuthService authService;
    @PostMapping("/login")
    public ResponseEntity<BaseLoginVO<BaseInfoVO>> login(@RequestBody @Valid AdminLoginRequestVO adminLoginRequestVO){
        return authService.login(adminLoginRequestVO);
    }

}
