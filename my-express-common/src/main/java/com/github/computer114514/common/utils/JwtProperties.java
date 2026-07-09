package com.github.computer114514.common.utils;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
@Data

public class JwtProperties {
    @Value("${jwt.secretKey}")
    public String jwtSecretKey;

    @Value("${jwt.expireTime}")
    public Long expireTime;
}
