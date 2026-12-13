package com.github.computer114514.organ.service;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import com.github.computer114514.organ.service.repository.TransportLineRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(classes = com.github.computer114514.organ.service.config.OrganServiceTestConfig.class)
public class testNeoLine {
    @Autowired
    private TransportLineRepository transportLineRepository;
    @Test
    public void testCreate(){
//        transportLineRepository.createLine(TransportLineDTO.builder().id(1145141919L).name("测试路线")
//                .firstId(114514L).secondId(114517L).type(1).updateTime(System.currentTimeMillis()).build());
        transportLineRepository.createLine(TransportLineDTO.builder().name("南宁江南接驳路线")
                .firstId(2069652937449537538L).secondId(
                        2069650771896827906L).type(3).updateTime(System.currentTimeMillis()).build());

    }
    @Test
    public void testUpdate(){
        transportLineRepository.updateLine(TransportLineDTO.builder().name("测试2路线")
                .firstId(114514L).secondId(114517L).type(1).build());
    }
    @Test
    public void testDelete(){
        TransportLineDTO lineDTO = TransportLineDTO.builder().name("测试2路线")
                .firstId(114514L).secondId(114517L).type(1).build();
//transportLineRepository.deleteLine(lineDTO);
    }
    @Test
    public  void testPage(){
        BasePageRequestDTO basePageRequestDTO = new BasePageRequestDTO();
        basePageRequestDTO.setPageNum(1);
        basePageRequestDTO.setPageSize(2);
        transportLineRepository.getPageLine(basePageRequestDTO);
    }
    @Test
    public void testGetOneAndHas(){
        transportLineRepository.getOneLine(2068882907082412033L,
                2068882907082412034L);
        System.out.println(transportLineRepository.hasLine(2068882907082412033L,
                2068882907082412034L));
    }

}
