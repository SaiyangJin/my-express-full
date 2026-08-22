package com.github.computer114514.oms.service.service.impl;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class TestServiceImpl {
    @Async("testTaskExecutor")
    //指定执行器bean名称，这样就有线程池了
    public void sleep() {
        System.out.println("睡觉异步方法调用成功！！！！");
    }
}
