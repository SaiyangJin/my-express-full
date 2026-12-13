package com.github.computer114514.common.properties;

import lombok.Data;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties("tiny-id")
@ConditionalOnProperty(prefix = "tiny-id" ,name = "baseUrl")
@Data
public class TinyIdProperties {
    private String baseUrl;
}
