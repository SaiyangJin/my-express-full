package com.github.computer114514.utils;

import cn.hutool.core.convert.Convert;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.github.computer114514.dto.UserInfoDTO;
import io.jsonwebtoken.*;

import io.jsonwebtoken.security.Keys;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;

@Component
public class JwtUtil {
    @Resource
    private JwtProperties jwtProperties;

    public String generateToken(UserInfoDTO userInfoDTO){
        //那么到底怎么制作token?
//        JwtBuilder jwtBuilder = new JwtBuilder();
//        jwtBuilder.setHeaderParam("userInfo",);

        String userName = userInfoDTO.getUserName();
        String account = userInfoDTO.getAccount();
        String phoneNumber = userInfoDTO.getPhoneNumber();

        HashMap<String, Object> claims = new HashMap<>();
        claims.put("userName",userName);
        claims.put("account",account);
        claims.put("phoneNumber",phoneNumber);

        //生成sk,不接受铭文字符串了，必须要转化为sk，才能签名。。。。
        SecretKey secretKey = Keys.hmacShaKeyFor(jwtProperties.getJwtSecretKey().getBytes(StandardCharsets.UTF_8));


        return Jwts.builder()
//                .setPayload(userInfoDTO.toString())
//                .setClaims(claims)
//                .setIssuedAt(new Date())
//                .setSubject(Convert.toStr(userInfoDTO.getId()))
//                .setExpiration(new Date(System.currentTimeMillis()+jwtProperties.expireTime))
//                .signWith(SignatureAlgorithm.HS256, jwtProperties.jwtSecretKey)
                .claims(claims)
                .issuedAt(new Date())
                .subject(Convert.toStr(userInfoDTO.getId()))
                .expiration(new Date(System.currentTimeMillis()+jwtProperties.expireTime))
                .signWith(secretKey)
                .compact();
    }

    public UserInfoDTO parseToken(String token){
        SecretKey secretKey = Keys.hmacShaKeyFor(jwtProperties.getJwtSecretKey().getBytes(StandardCharsets.UTF_8));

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

        UserInfoDTO userInfoDTO = new UserInfoDTO();
        userInfoDTO.setUserName(userName);
        userInfoDTO.setAccount(account);
        userInfoDTO.setPhoneNumber(phoneNumber);
        userInfoDTO.setId(Convert.toLong(id));

        return  userInfoDTO;

    }

}

