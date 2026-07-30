package com.github.computer114514.common.interceptor;

import cn.hutool.core.util.ArrayUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.properties.JwtProperties;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
@EnableConfigurationProperties(JwtProperties.class)
public abstract class TokenInterceptor implements HandlerInterceptor {
    @Resource
    protected JwtProperties jwtProperties;

    String[] whiteLists=new String[]{
            "/user/auth/login",
            "/courier/login",
            "/driver/login",
            "/driver/captcha",
            "/user/oss/sign",
            "/manager/login"
    };
    @Override
    public abstract   boolean  preHandle(HttpServletRequest request, HttpServletResponse response, Object handler);

    abstract public <T extends BaseInfoDTO> T checkToken(String token);

    public boolean inWhiteList(String url){
        return ArrayUtil.contains(whiteLists, url);
    }

}
