package com.github.computer114514;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.json.JSONUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.computer114514.domian.entity.node.AgencyNodeEntity;
import com.github.computer114514.domian.entity.node.OTCNodeEntity;
import com.github.computer114514.dto.manager.organ.OrganCreateDTO;
import com.github.computer114514.service.neo4j.AgencyService;
import com.github.computer114514.service.neo4j.OTCService;
import com.github.computer114514.service.neo4j.TTCService;
import jakarta.annotation.Resource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.Map;

@SpringBootTest

public class TestNeo4j {
    @Resource
    private AgencyService agencyService;
    @Resource
    private TTCService ttcService;
    @Resource
    private OTCService otcService;
    @Test
    public void testBaseService(){
        OTCNodeEntity byBid = otcService.getByBid(2069381272622809090L);
        System.out.println(byBid);
    }
    @Test
    public void testCreateOrUpdate(){

        long createOtcBid = IdWorker.getId();

        OrganCreateDTO organCreateOTCDTO = OrganCreateDTO.builder()
                .firstName("华北转运中心")
                .firstBid(createOtcBid)
                .longitude(116.36585)
                .latitude(39.9126)
                .parentId(null)
                .build();
        long createTTCBid = IdWorker.getId();

        OrganCreateDTO organCreateTTCDTO = OrganCreateDTO.builder()
                .firstName("北京分拣中心")
                .firstBid(createTTCBid)
                .longitude(116.2977)
                .latitude(39.959893)
                .parentId(createOtcBid)
                .build();

        long createBid = IdWorker.getId();
//        long targetBid = 114516L;
        OrganCreateDTO organCreateAgencyDTO = OrganCreateDTO.builder()
                .firstName("东城营业部")
                .firstBid(createBid)
                .longitude(116.416334)
                .latitude(39.928359)
                .parentId(createTTCBid)
                .build();
//                .endBid(targetBid)
//                .inBid(1919811L)
//                .inName("鼓楼南京接驳")
//                .inTime(1000L)
//                .inDistance(100000L)
//                .inCost(10000L)
//                .inStartId(createBid)
//                .inEndId(targetBid)
//                .outBid(1919812L)
//                .outName("南京鼓楼接驳")
//                .outTime(1000L)
//                .outDistance(1000L)
//                .outCost(1000L)
//                .outStartId(targetBid)
//                .outEndId(createBid)
//                .build();

        Map<String, Object> agencyMap = BeanUtil.beanToMap(organCreateAgencyDTO);
        Map<String, Object> otcMap = BeanUtil.beanToMap(organCreateOTCDTO);
        Map<String, Object> ttcMap = BeanUtil.beanToMap(organCreateTTCDTO);

        otcService.createOrUpdateOTC(otcMap);
        agencyService.createOrUpdateAgency(agencyMap);
        ttcService.createOrUpdateTTC(ttcMap);

    }
    @Test
    public void testDeleteByBid(){
        Long byBid = ttcService.deleteByBid(2068543147285557250L);
        System.out.println(byBid);
    }
    @Test
    public void testUpdate(){
        OrganCreateDTO lineCreateDTO = OrganCreateDTO.builder()
                .firstName("谷楼区营业部")
                .firstBid(2068878997680754690L)
                .longitude(116.395937)
                .latitude(39.940781).build();
//这个bid，有的话更像，没有的话创建。。。
        Map<String, Object> map = BeanUtil.beanToMap(lineCreateDTO);

        ttcService.updateTTC(map);
        System.out.println();
    }
    @Test
    public void testFindAll(){
        System.out.println(JSONUtil.toJsonStr(otcService.findAll()));
    }

}
