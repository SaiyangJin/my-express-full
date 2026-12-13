package com.github.computer114514.user.controller;

import com.github.computer114514.common.entity.ResponseEntity;

import com.github.computer114514.user.service.AuthService;
import com.github.computer114514.user.vo.UserBaseLoginVO;
import com.github.computer114514.user.vo.UserLoginRequestVO;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 用户端鉴权接口
 */
@RestController
@RequestMapping("/auth")
public class AuthController {
    @Resource
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<UserBaseLoginVO> login(@RequestBody @Valid UserLoginRequestVO userLoginRequestVO){
        UserBaseLoginVO userBaseLoginVO = authService.login(userLoginRequestVO);
        return ResponseEntity.success(userBaseLoginVO);
    }

}
