package com.github.computer114514.oms.service.service.impl;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class TestServiceImpl {
    private static final Logger log = LoggerFactory.getLogger(TestServiceImpl.class);

    @Async("testTaskExecutor")
    public void sleep() {
        log.info("睡觉异步方法调用成功！！！！ 当前线程: {}", Thread.currentThread().getName());
    }
}