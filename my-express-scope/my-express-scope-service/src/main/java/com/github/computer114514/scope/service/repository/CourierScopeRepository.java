package com.github.computer114514.scope.service.repository;

import com.github.computer114514.scope.service.entity.CourierScopeEntity;
import org.springframework.data.mongodb.repository.MongoRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface CourierScopeRepository extends MongoRepository<CourierScopeEntity,String> {

}
