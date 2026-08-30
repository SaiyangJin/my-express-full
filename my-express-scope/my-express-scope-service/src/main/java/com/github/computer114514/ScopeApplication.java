package com.github.computer114514;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients(basePackages = {
        "com.github.computer114514.scope.api",
        "com.github.computer114514.courier.api"
})
@SpringBootApplication
@ComponentScan({"com.github.computer114514.scope", "com.github.computer114514.common"})
public class ScopeApplication {
    public static void main(String[] args) {
        SpringApplication.run(ScopeApplication.class, args);
    }
}