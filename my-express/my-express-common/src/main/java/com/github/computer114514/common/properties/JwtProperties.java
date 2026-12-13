package com.github.computer114514.common.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

@Data
@Lazy
@ConfigurationProperties("jwt")
@ConditionalOnProperty(prefix = "jwt",name = "secretKey")
public class JwtProperties {
    public String secretKey;

    public Long expireTime;
}
