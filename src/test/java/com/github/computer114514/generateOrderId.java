package com.github.computer114514;

import com.github.computer114514.common.utils.GenerateIdUtil;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class generateOrderId {
    @Resource
    private GenerateIdUtil generateIdUtill;
    @Test
    public void generateId(){
        System.out.println(generateIdUtill.generateOrderId());
    }
}
