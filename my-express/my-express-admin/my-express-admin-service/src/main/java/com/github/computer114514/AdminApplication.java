package com.github.computer114514;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.context.annotation.ComponentScan;

// Deleted:@EnableFeignClients
@EnableDiscoveryClient
@SpringBootApplication
@ComponentScan({"com.github.computer114514.admin", "com.github.computer114514.common"})
public class AdminApplication {
    public static void main(String[] args) {
        SpringApplication.run(AdminApplication.class,args);
    }

}