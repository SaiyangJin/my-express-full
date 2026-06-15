package com.github.computer114514.controller;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.dto.UserLoginDTO;
import com.github.computer114514.service.AuthService;
import com.github.computer114514.vo.UserInfoVO;
import com.github.computer114514.vo.UserLoginVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {
    @Resource
    private AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<UserLoginVO> login(@RequestBody UserLoginDTO userLoginDTO){
        return authService.login(userLoginDTO);
    }

}
