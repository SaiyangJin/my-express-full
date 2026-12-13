package com.github.computer114514;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients(basePackages = {
        "com.github.computer114514.base.api",
        "com.github.computer114514.driver.api",
        "com.github.computer114514.organ.api",
        "com.github.computer114514.transport.api"
})
@SpringBootApplication
@EnableDiscoveryClient
@ComponentScan({"com.github.computer114514.driver", "com.github.computer114514.common"})
public class DriverApplication {
    public static void main(String[] args) {
        SpringApplication.run(DriverApplication.class,args);
    }
}