package com.github.computer114514.courier.service.mq;

import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ConsumeDLQTest {
    @Resource
    public  ConsumeDLQ consumeDLQ;

    //测试ConsumeDLQ 的 consumeCourierDLQ方法
    @Test
    void consumeCourierDLQ() {
        consumeDLQ.consumeCourierDLQ();
    }
}