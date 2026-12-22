package com.github.computer114514.base.service.timer;

import com.github.computer114514.BaseApplication;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = BaseApplication.class)
class OutboxRelayTest {
    @Resource
    private OutboxRelay outboxRelay;

    @Test
    void consumeMessageBox() {
        outboxRelay.consumeMessageBox();
    }
}
