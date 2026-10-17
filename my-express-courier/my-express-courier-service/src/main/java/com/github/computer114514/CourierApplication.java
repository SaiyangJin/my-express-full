package com.github.computer114514;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients(basePackages = {
        "com.github.computer114514.courier.api",
        "com.github.computer114514.organ.api",
        "com.github.computer114514.scope.api",
        "com.github.computer114514.oms.api"
})
@EnableDiscoveryClient
@SpringBootApplication
@ComponentScan({"com.github.computer114514.courier", "com.github.computer114514.common"})
public class CourierApplication {
    public static void main(String[] args) {
        SpringApplication.run(CourierApplication.class,args);
    }
}