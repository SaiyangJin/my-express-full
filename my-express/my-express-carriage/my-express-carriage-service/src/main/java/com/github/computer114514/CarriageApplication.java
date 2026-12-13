package com.github.computer114514;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@EnableFeignClients(basePackages = "com.github.computer114514.carriage.api")
@EnableDiscoveryClient
@SpringBootApplication
@ComponentScan({"com.github.computer114514.carriage", "com.github.computer114514.common"})
public class CarriageApplication {
    public static void main(String[] args) {
        SpringApplication.run(CarriageApplication.class,args);
    }
}