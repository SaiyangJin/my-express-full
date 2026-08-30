package com.github.computer114514;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.ComponentScans;

@EnableFeignClients(basePackages = {
        "com.github.computer114514.user.api",
        "com.github.computer114514.courier.api"
})
@EnableDiscoveryClient
@SpringBootApplication
@ComponentScan({
    "com.github.computer114514.common",
    "com.github.computer114514.base"
})
public class BaseApplication {
    public static void main(String[] args) {
        SpringApplication.run(BaseApplication.class,args);
    }
}
