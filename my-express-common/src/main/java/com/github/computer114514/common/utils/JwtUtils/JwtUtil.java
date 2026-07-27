package com.github.computer114514.common.utils.JwtUtils;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.properties.JwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.Resource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
@EnableConfigurationProperties(JwtProperties.class)
public class JwtUtil <T extends BaseInfoDTO>{
    @Resource
    protected JwtProperties jwtProperties;

    public String generateToken(T baseInfoDTO){
        Map<String, Object> baseInfoDTOMap = BeanUtil.beanToMap(baseInfoDTO);
        //这样就可以把BaseInfoDTO变成Claims了
        HashMap<String, Object> claims = new HashMap<>(baseInfoDTOMap);
        //生成sk,不接受铭文字符串了，必须要转化为sk，才能签名。。。。
        SecretKey secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecretKey().getBytes(StandardCharsets.UTF_8));

        return Jwts.builder()
//                .setPayload(userInfoDTO.toString())
//                .setClaims(claims)
//                .setIssuedAt(new Date())
//                .setSubject(Convert.toStr(userInfoDTO.getId()))
//                .setExpiration(new Date(System.currentTimeMillis()+jwtProperties.expireTime))
//                .signWith(SignatureAlgorithm.HS256, jwtProperties.jwtSecretKey)
                .claims(claims)
                .issuedAt(new Date())
                .subject(Convert.toStr(baseInfoDTO.getId()))
                .expiration(new Date(System.currentTimeMillis()+jwtProperties.expireTime))
                .signWith(secretKey)
                .compact();
    }

    public BaseInfoDTO parseToken(String token){
        SecretKey secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecretKey().getBytes(StandardCharsets.UTF_8));

        //解析token
        Claims claims = Jwts.parser()
//                .setSigningKey(jwtProperties.jwtSecretKey)
//                .parseClaimsJws(token)
//                .getBody();
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String userName = claims.get("userName", String.class);
        String account = claims.get("account", String.class);
        String phoneNumber = claims.get("phoneNumber", String.class);
        String id = claims.getSubject();

        BaseInfoDTO userInfoDTO = new BaseInfoDTO();
        userInfoDTO.setName(userName);
        userInfoDTO.setAccount(account);
        userInfoDTO.setPhone(phoneNumber);
        userInfoDTO.setId(Convert.toLong(id));

        return  userInfoDTO;

    }

}

