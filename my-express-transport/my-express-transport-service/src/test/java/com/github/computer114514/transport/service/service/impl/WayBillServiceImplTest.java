package com.github.computer114514.transport.service.service.impl;

import org.junit.jupiter.api.Test;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import static org.junit.jupiter.api.Assertions.*;
@Component
class WayBillServiceImplTest {
    @Scheduled(fixedDelay = 5000)
    @Test
    public void testSchedule(){
        System.out.println("干就完了");
    }

}