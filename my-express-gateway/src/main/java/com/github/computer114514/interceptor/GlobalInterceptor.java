package com.github.computer114514.interceptor;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ArrayUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;

import com.github.computer114514.JwtProperties;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.annotation.Nonnull;
import jakarta.annotation.Resource;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
@Component
@EnableConfigurationProperties(JwtProperties.class)
public class GlobalInterceptor implements GlobalFilter, Ordered {
    @Resource
    private JwtProperties jwtProperties;
    String[] whiteLists=new String[]{
            "/user/auth/login",
            "/courier/login",
            "/driver/login",
            "/driver/captcha",
            "/user/oss/sign",
            "/manager/login"
    };
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();
        if (inWhiteList(path)) {
            return chain.filter(exchange);
        }
        //注意！token一定要截取。因为有bearer
        if(ObjectUtil.isEmpty(request.getHeaders().get("Authorization"))
                || CollUtil.isEmpty(request.getHeaders().get("Authorization"))){
//            throw new MyWebException(BaseException.TOKEN_VALID_FAILED);
            return authFalse(exchange);
        }
        String token = request.getHeaders().getFirst("Authorization");
        //String token=request.getHeader("Authorization");
        if(StrUtil.startWith(token,"Bearer ")){
            token = StrUtil.sub(token,7,token.length());
        }
        //校验token咯。
        try {
             checkToken(token);
        } catch (Exception e) {
            return authFalse(exchange);
        }
        ServerHttpRequest authorization = request.mutate().header("Authorization", token).build();
        return chain.filter(exchange.mutate().request(authorization).build());
    }

    @Nonnull
    private static Mono<Void> authFalse(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatusCode.valueOf(401));
        return response.setComplete();
    }

    public void checkToken(String token) {
        SecretKey secretKey = Keys.hmacShaKeyFor(jwtProperties.getSecretKey().getBytes(StandardCharsets.UTF_8));
        //解析token
        Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    public boolean inWhiteList(String url){
        return ArrayUtil.contains(whiteLists, url);
    }


    @Override
    public int getOrder() {
        return 0;
    }
}
