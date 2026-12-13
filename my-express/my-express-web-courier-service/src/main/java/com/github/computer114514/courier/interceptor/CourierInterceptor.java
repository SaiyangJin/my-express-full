package com.github.computer114514.courier.interceptor;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.enums.BaseException;
import com.github.computer114514.common.enums.AuthExceptionEnum;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.interceptor.TokenInterceptor;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.courier.domain.dto.courier.CourierBaseInfoDTO;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class CourierInterceptor extends TokenInterceptor {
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
//        if(ObjectUtil.isEmpty(request.getHeader("Authorization"))){
//            throw new MyWebException(BaseException.TOKEN_VALID_FAILED);
//
//        }
        String token=request.getHeader("Authorization");
//        if(StrUtil.startWith(token,"Bearer ")){
//            token = StrUtil.sub(token,7,request.getHeader("Authorization").length());
//        }
        if(ObjectUtil.isEmpty(token)){
            return false;
        }
        //校验token咯。
        CourierBaseInfoDTO courierBaseInfoDTO= checkToken(token);

//        try {
//        } catch (Exception e) {
//            throw new MyWebException(AuthExceptionEnum.LOGIN_EXPIRED);
//        }
//        if(ObjectUtil.isEmpty(courierBaseInfoDTO)){
//            return false;
//        }
        //恭喜，校验通过，存储到线程中
        holderUtil.save(courierBaseInfoDTO);
        //放行
        return true;
    }

    @Override
    public CourierBaseInfoDTO checkToken(String token) {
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
        String image = claims.get("image", String.class);
        String id = claims.getSubject();

        CourierBaseInfoDTO courierBaseInfoDTO = new CourierBaseInfoDTO();
        courierBaseInfoDTO.setName(userName);
        courierBaseInfoDTO.setAccount(account);
        courierBaseInfoDTO.setPhone(phoneNumber);
        courierBaseInfoDTO.setId(Convert.toLong(id));
        courierBaseInfoDTO.setImage(image);

        return  courierBaseInfoDTO;
    }
}
