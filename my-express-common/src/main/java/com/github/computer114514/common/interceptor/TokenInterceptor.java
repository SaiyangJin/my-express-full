package com.github.computer114514.common.interceptor;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.common.utils.JwtProperties;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;


@Component
public abstract class TokenInterceptor implements HandlerInterceptor {
    @Resource
    protected JwtProperties jwtProperties;



     String[] whiteLists=new String[]{
                "/auth/login",
            "/courier/login",
             "/driver/login",
             "/driver/captcha"
     };
    @Override
    public abstract   boolean  preHandle(HttpServletRequest request, HttpServletResponse response, Object handler);

    abstract public <T extends BaseInfoDTO> T checkToken(String token);

    public boolean inWhiteList(String url){
        return ArrayUtil.contains(whiteLists, url);
    }

}
