package com.github.computer114514.controller.userEnd;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.dto.UserLoginDTO;
import com.github.computer114514.service.AuthService;
import com.github.computer114514.vo.UserBaseLoginVO;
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
    public ResponseEntity<UserBaseLoginVO> login(@RequestBody @Valid UserLoginDTO userLoginDTO){
        UserBaseLoginVO userBaseLoginVO = authService.login(userLoginDTO);
        return ResponseEntity.success(userBaseLoginVO);
    }

}
