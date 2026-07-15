package com.github.computer114514;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@MapperScan("com.github.computer114514.**.mapper")
public class MyExpressApplication {
    public static void main(String[] args) {
        SpringApplication.run(MyExpressApplication.class,args);
    }
}
