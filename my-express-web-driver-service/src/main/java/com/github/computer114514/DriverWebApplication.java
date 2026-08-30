package com.github.computer114514;

import com.baomidou.mybatisplus.autoconfigure.MybatisPlusAutoConfiguration;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceTransactionManagerAutoConfiguration;
import org.springframework.boot.autoconfigure.neo4j.Neo4jAutoConfiguration;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication(exclude = {
        DataSourceAutoConfiguration.class,
        DataSourceTransactionManagerAutoConfiguration.class,
        MybatisPlusAutoConfiguration.class,
        Neo4jAutoConfiguration.class
})
@EnableFeignClients(basePackages = {
        "com.github.computer114514.driver.api",
        "com.github.computer114514.organ.api",
        "com.github.computer114514.base.api",
        "com.github.computer114514.transport.api",
        "com.github.computer114514.oms.api"
})
@ComponentScan({"com.github.computer114514.web.driver", "com.github.computer114514.common"})
public class DriverWebApplication {
    public static void main(String[] args) {
        SpringApplication.run(DriverWebApplication.class, args);
    }
}