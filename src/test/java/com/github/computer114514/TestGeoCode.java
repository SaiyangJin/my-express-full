package com.github.computer114514;

import com.github.computer114514.service.AMapService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
public class TestGeoCode {
    @Resource
    private AMapService aMapService;
    @Test
    public void testGeoCode(){
        aMapService.geoCode("江苏省南通市海门区三厂镇");
    }

}
