package com.github.computer114514;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.domian.entity.mongo.CourierScopeEntity;
import com.github.computer114514.dto.mongo.CourierScopeDTO;
import com.github.computer114514.service.mongo.CourierScopeService;
import com.mongodb.client.result.DeleteResult;
import com.mongodb.client.result.UpdateResult;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;

import java.util.List;

@SpringBootTest
public class TestMongo {
    @Autowired
    private CourierScopeService courierScopeService;
    @Autowired
    private MongoTemplate mongoTemplate;
    @Test
    public void testCreate(){
        CourierScopeDTO courierScopeDTO = CourierScopeDTO.builder().courierId(2070347814768361473L).name("悟空").build();
        List<CourierScopeEntity> all = courierScopeService.findAll();
        System.out.println(all);
    }
    @Test
    public void checkDb(){
        System.out.println(mongoTemplate.getDb().getName());
    }
    @Test
    void testUpdate(){
        CourierScopeDTO courierScopeDTO = CourierScopeDTO.builder().courierId(2070347814768361473L).name("卡卡罗特").build();
        Query query = Query.query(Criteria.where("_id").is("6a3f3e407218d45440d5b487"));
        Update update = new Update();
        if(ObjectUtil.isNotEmpty(courierScopeDTO.getCourierId())){
            update.set("courierId",courierScopeDTO.getCourierId());
        }
        if(ObjectUtil.isNotEmpty(courierScopeDTO.getName())){
            update.set("name",courierScopeDTO.getName());
        }
        UpdateResult updateResult = mongoTemplate.updateFirst(query, update, CourierScopeEntity.class);
        assert updateResult.wasAcknowledged();
    }
    @Test
    void testDelete(){
        Query query = Query.query(Criteria.where("_id").is("6a3f3e407218d45440d5b487"));
        DeleteResult remove = mongoTemplate.remove(query, CourierScopeEntity.class);
        assert remove.wasAcknowledged();
    }
    @Test
    void testFindByCourierId(){
        courierScopeService.findOneByCourierId(2070348100002004993L);
    }

}
