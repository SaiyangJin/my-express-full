package com.github.computer114514.user.service.controller;

import com.github.computer114514.user.domain.dto.UserBaseInfoDTO;
import com.github.computer114514.user.domain.dto.UserLoginDTO;
import com.github.computer114514.user.domain.dto.UserLoginResponseDTO;
import com.github.computer114514.user.service.service.UserService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController // ⭐ 必须加！相当于 @Controller + @ResponseBody，否则无法返回 JSON
@RequestMapping("/user")
@Validated // ⭐ 必须加！用于触发 @PathVariable、@RequestParam 等简单参数的校验
public class UserController {

    @Resource
    private UserService userService;

    @PostMapping("/login")
    public UserLoginResponseDTO login(@RequestBody @Valid UserLoginDTO userLoginDTO) {
        return userService.login(userLoginDTO);
    }

    @GetMapping("/{userId}")
    public UserBaseInfoDTO getByUserId(
            @PathVariable("userId") @NotNull(message = "用户ID不能为空") Long userId) {
        return userService.getByUserId(userId);
    }
}