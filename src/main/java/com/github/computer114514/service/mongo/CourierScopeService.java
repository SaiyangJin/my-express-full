package com.github.computer114514.service.mongo;

import com.github.computer114514.domian.entity.mongo.CourierScopeEntity;
import com.github.computer114514.dto.mongo.CourierScopeDTO;

import java.util.List;

public interface CourierScopeService {
    boolean create(CourierScopeDTO courierScopeDTO);

    List<CourierScopeEntity> findAll();
}
