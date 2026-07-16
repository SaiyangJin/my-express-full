package com.github.computer114514;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class MyExpressApplication {
    public static void main(String[] args) {
        ConfigurableApplicationContext context = SpringApplication.run(MyExpressApplication.class, args);
        System.out.println("====== Bean 是否存在？ ======");
        System.out.println(context.containsBean("TruckFeign"));

    }
}
