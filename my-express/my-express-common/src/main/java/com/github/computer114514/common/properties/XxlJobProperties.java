package com.github.computer114514.common.properties;

import lombok.Data;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

@Data
@ConfigurationProperties("xxl.job")
@ConditionalOnProperty(prefix = "xxl.job",name = "admin.addresses")
public class XxlJobProperties {
    private admin admin=new admin();

    private executor executor=new executor();

    private String accessToken;

    @Data
    public static class admin{
        private String addresses;
    }


    @Data
    public static class executor{
        private String appname;

        private String address;

        private String ip;

        private int port;

        private String logpath;

        private int logretentiondays;
    }
}
