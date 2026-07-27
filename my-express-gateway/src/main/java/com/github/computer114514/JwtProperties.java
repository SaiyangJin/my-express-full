package com.github.computer114514;

import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;

@Data
@ConfigurationProperties("jwt")
@ConditionalOnProperty(prefix = "jwt",name = "secretKey")
public class JwtProperties {
    public String secretKey;

    public Long expireTime;
}
