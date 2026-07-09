package com.github.computer114514.organ.service.config;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.data.mongo.MongoDataAutoConfiguration;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.boot.autoconfigure.mongo.MongoAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;

@SpringBootApplication (
        exclude = {
DataSourceAutoConfiguration .class,           // 排除 MySQL
MongoAutoConfiguration .class,                // 排除 MongoDB
MongoDataAutoConfiguration .class             // 排除 MongoDB Data
    }
) // 充当本模块的"假启动类"
@ComponentScan(basePackages = {
        "com.github.computer114514.organ.service.repository"
})
public class OrganServiceTestConfig {
}