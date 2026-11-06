package com.github.computer114514.common.mysql;

import com.zaxxer.hikari.HikariDataSource;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * 数据库连接配置对象
 */
@Configuration
public class DataSourceConfig {

    /**
     *  读取写数据库配置
     */
    @Bean
    @ConfigurationProperties("app.datasource.write")
    public DataSourceProperties writeDataSourceProperties() {
        return new DataSourceProperties();
    }

    /**
     *  读取读数据库配置
     */
    @Bean
    @ConfigurationProperties("app.datasource.read")
    public DataSourceProperties readDataSourceProperties() {
        return new DataSourceProperties();
    }

    /**
     *  创建写数据库实例
     */
    @Bean
    public DataSource writeDataSource(
            @Qualifier("writeDataSourceProperties") DataSourceProperties properties) {
        //获取到写数据库配置，创建实例
        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    /**
     *  创建读数据库实例
     */
    @Bean
    public DataSource readDataSource(
            @Qualifier("readDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    /**
     * 关键总开关，把write和writeDataSource对应起来，把read和readDataSource对应起来
     */
    @Bean
    @Primary
    public DataSource routingDataSource(
            @Qualifier("writeDataSource") DataSource write,
            @Qualifier("readDataSource") DataSource read) {
        /*
          创建路由对象
         */
        CustomizedRoutingDatasource routing = new CustomizedRoutingDatasource();

        //把key和连接对象对应起来
        Map<Object, Object> targets = new HashMap<>();
        targets.put("write", write);
        targets.put("read", read);

        //加入到自定义的Customized类中
        routing.setTargetDataSources(targets);
        routing.setDefaultTargetDataSource(write);
        routing.afterPropertiesSet();

        return routing;
    }
}


