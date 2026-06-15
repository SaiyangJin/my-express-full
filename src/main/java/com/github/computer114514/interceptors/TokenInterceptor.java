package com.github.computer114514.interceptors;

import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.computer114514.dto.UserInfoDTO;
import com.github.computer114514.utils.JwtUtil;
import com.github.computer114514.utils.UserHolderUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.ArrayList;

@Component
public class TokenInterceptor implements HandlerInterceptor {
    @Resource
            private JwtUtil jwtUtil;
    @Resource
            private UserHolderUtil userHolderUtil;

//     ArrayList<String> whiteLists=new ArrayList<>();
     String[] whiteLists=new String[]{
             "/auth/login"
};

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        //request请求中，如果是登录请求，直接放行，如果不在白名单，就要验证token哦。
        String requestURI = request.getRequestURI();
        if(ArrayUtil.contains(whiteLists,requestURI)){
            return true;
        }
        //注意！token一定要截取。因为有bearer
        if(ObjectUtil.isEmpty(request.getHeader("Authorization"))){
            return false;
        }
        String token = StrUtil.sub(request.getHeader("Authorization"),7,request.getHeader("Authorization").length());
        //校验token咯。
        UserInfoDTO userInfoDTO;
        try {
            userInfoDTO = jwtUtil.parseToken(token);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        if(ObjectUtil.isEmpty(userInfoDTO)){
            return false;
        }
        //恭喜，校验通过，存储到线程中
        userHolderUtil.save(userInfoDTO);
        //放行
        return true;
    }
}
