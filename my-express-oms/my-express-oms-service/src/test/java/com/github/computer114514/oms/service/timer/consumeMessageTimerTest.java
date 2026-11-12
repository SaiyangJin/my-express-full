package com.github.computer114514.oms.service.timer;

import com.github.computer114514.OmsApplication;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = OmsApplication.class)
class consumeMessageTimerTest {
    @Resource
    private consumeMessageTimer consumeMessageTimer;
    @Test
    void consumeClaimedMessageBox() {
        consumeMessageTimer.consumeMessageBox();
    }
}