package com.github.computer114514.transport.service.config;

import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.jdbc.DataSourceAutoConfiguration;
import org.springframework.data.neo4j.repository.config.EnableNeo4jRepositories;

@SpringBootApplication(exclude = {DataSourceAutoConfiguration.class})
//如果继承了neo4jrepo
@EnableNeo4jRepositories(basePackages = "com.github.computer114514.track.service.repository")
//@ComponentScan(basePackages = {
//        "com.github.computer114514.track.service"
//})
public class TrackServiceConfig {

}
