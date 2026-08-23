package com.github.computer114514.oms.service.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;
import java.util.concurrent.ThreadPoolExecutor;

@Configuration
public class ThreadPoolConfig {
    @Bean("testTaskExecutor")
    public Executor testTaskExecutor() {
        ThreadPoolTaskExecutor threadPoolExecutor = new ThreadPoolTaskExecutor();
        threadPoolExecutor.setCorePoolSize(16);
        //这个是cpu密集型异步任务，所以设置成核*2以上，用于提高cpu的利用率
        threadPoolExecutor.setMaxPoolSize(500);
        //最大线程池容量，QPS*响应时间==最大线程数（同时处理几个请求），最大就是应对大促的，平时就是核心线程即可
        threadPoolExecutor.setQueueCapacity(5000);
        //最大队列容量设置为，每秒QPS*前端最大容忍时间
        threadPoolExecutor.setKeepAliveSeconds(60);
        threadPoolExecutor.setThreadNamePrefix("testThreadPool-");
        //方便排查
        threadPoolExecutor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        //拒绝策略：让tomcat线程池处理请求去。
        threadPoolExecutor.initialize();
        //初始化
        return threadPoolExecutor;
    }
}
