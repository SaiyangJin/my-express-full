package com.github.computer114514;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableFeignClients(basePackages = {
        "com.github.computer114514.carriage.api",
        "com.github.computer114514.courier.api",
        "com.github.computer114514.oms.api",
        "com.github.computer114514.scope.api",
        "com.github.computer114514.transport.api"
})
@SpringBootApplication
@EnableDiscoveryClient
@EnableScheduling
@EnableAsync
@ComponentScan({"com.github.computer114514.oms", "com.github.computer114514.common"})
public class OmsApplication {
    public static void main(String[] args) {
        SpringApplication.run(OmsApplication.class,args);
    }
}