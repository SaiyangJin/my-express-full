package com.github.computer114514.driver.service.service.impl;

import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.domain.enums.TransportTaskStatusEnum;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class TransportTaskImplTest {

    @Test
    void dispatchTransportTask() {
        TransportTaskImpl transportTask = new TransportTaskImpl();
        TransportTaskDTO build = TransportTaskDTO.builder().startId(2068882907082412033L).endId(
                        2068878997680754690L).truckId(2078354280951455745L)
                .weight(9000000).volume(2500000).status(TransportTaskStatusEnum.CREATED).build();
        transportTask.dispatchTransportTask(build);
    }

    @Test
    void getById() {
    }

    @Test
    void hasTask() {
    }
}