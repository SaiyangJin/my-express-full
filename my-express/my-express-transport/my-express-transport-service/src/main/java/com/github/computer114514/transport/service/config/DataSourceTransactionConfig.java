package com.github.computer114514.transport.service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.datasource.DataSourceTransactionManager;

import javax.sql.DataSource;

/**
 * transport-service 同时引入了 Neo4j 和 MySQL，
 * 默认的 @Transactional 可能绑定到 Neo4jTransactionManager，
 * 这里显式声明 MySQL 的数据源事务管理器，供 @Transactional(transactionManager = "dataSourceTransactionManager") 使用。
 */
@Configuration
public class DataSourceTransactionConfig {

    @Bean("dataSourceTransactionManager")
    public DataSourceTransactionManager dataSourceTransactionManager(DataSource dataSource) {
        return new DataSourceTransactionManager(dataSource);
    }
}
