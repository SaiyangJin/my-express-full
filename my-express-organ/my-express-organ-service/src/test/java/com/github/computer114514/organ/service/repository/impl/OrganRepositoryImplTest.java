package com.github.computer114514.organ.service.repository.impl;

import com.github.computer114514.organ.service.repository.OrganRepository;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class OrganRepositoryImplTest {
    @Resource
    private OrganRepository organRepository;
    @Test
    public void getByIds(){
        System.out.println(organRepository.getByIds(List.of(2069650771896827906L,
                2068879663379767300L)));
    }

}