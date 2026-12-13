package com.github.computer114514.user.interceptor;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.interceptor.TokenInterceptor;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.common.properties.JwtProperties;
import com.github.computer114514.user.domain.dto.UserBaseInfoDTO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
@EnableConfigurationProperties(JwtProperties.class)
public class UserTokenInterceptor extends TokenInterceptor {
    @Resource
    private JwtProperties jwtProperties;
    @Resource
    private HolderUtil<BaseInfoDTO> holderUtil;
    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        //request请求中，如果是登录请求，直接放行，如果不在白名单，就要验证token哦。
        String requestURI = request.getRequestURI();
        if (super.inWhiteList(requestURI)) {
            return true;
        }
//        //注意！token一定要截取。因为有bearer
        String token = request.getHeader("Authorization");
//        if(StrUtil.startWith(token,"Bearer ")){
//            token = StrUtil.sub(token,7, token.length());
//        }
        //校验token咯。
        UserBaseInfoDTO userBaseInfoDTO=checkToken(token);
//        if(ObjectUtil.isEmpty(userBaseInfoDTO)){
//            return false;
//        }
        //恭喜，校验通过，存储到线程中
        holderUtil.save(userBaseInfoDTO);
        //放行
        return true;
    }

    @Override
    public UserBaseInfoDTO checkToken(String token) {
        SecretKey secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecretKey().getBytes(StandardCharsets.UTF_8));
        //解析token
        Claims claims = Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String userName = claims.get("userName", String.class);
        String account = claims.get("account", String.class);
        String phoneNumber = claims.get("phoneNumber", String.class);
        String id = claims.getSubject();

        UserBaseInfoDTO userBaseInfoDTO = new UserBaseInfoDTO();
        userBaseInfoDTO.setName(userName);
        userBaseInfoDTO.setAccount(account);
        userBaseInfoDTO.setPhone(phoneNumber);
        userBaseInfoDTO.setId(Convert.toLong(id));

        return  userBaseInfoDTO;
    }
}
