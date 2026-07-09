package com.github.computer114514.common.interceptor;

import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.utils.JwtUtil;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Component;

@Component
public class CourierInterceptor extends TokenInterceptor {
    @Resource
    private JwtUtil jwtUtil;

    @Override
    public BaseInfoDTO checkToken(String token) {
//        UserInfoDTO userInfoDTO;
        try {
            return jwtUtil.parseToken(token);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }
}
