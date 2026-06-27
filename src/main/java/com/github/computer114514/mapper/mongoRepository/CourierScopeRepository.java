package com.github.computer114514.mapper.mongoRepository;

import com.github.computer114514.domian.entity.mongo.CourierScopeEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourierScopeRepository extends MongoRepository<CourierScopeEntity,String> {

}
