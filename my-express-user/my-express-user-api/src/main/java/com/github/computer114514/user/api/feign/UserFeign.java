package com.github.computer114514.user.api.feign;

import com.github.computer114514.user.domain.dto.UserBaseInfoDTO;
import com.github.computer114514.user.domain.dto.UserLoginDTO;
import com.github.computer114514.user.domain.dto.UserLoginResponseDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@FeignClient(name = "user-service")
public interface UserFeign {

    @PostMapping("/user/login")
    UserLoginResponseDTO login(@RequestBody UserLoginDTO userLoginDTO);

    @GetMapping("/user/{userId}")
    UserBaseInfoDTO getByUserId(@PathVariable("userId") Long userId);
}