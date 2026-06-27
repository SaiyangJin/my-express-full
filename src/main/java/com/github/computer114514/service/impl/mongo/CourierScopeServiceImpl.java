package com.github.computer114514.service.impl.mongo;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.domian.entity.mongo.CourierScopeEntity;
import com.github.computer114514.dto.mongo.CourierScopeDTO;
import com.github.computer114514.mapper.mongoRepository.CourierScopeRepository;
import com.github.computer114514.service.mongo.CourierScopeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourierScopeServiceImpl implements CourierScopeService {
    @Autowired
    private CourierScopeRepository courierScopeRepository;
    @Override
    public boolean create(CourierScopeDTO courierScopeDTO) {
        //怎么查入？
        CourierScopeEntity courierScopeEntity = BeanUtil.copyProperties(courierScopeDTO, CourierScopeEntity.class);
        try{
            courierScopeRepository.insert(courierScopeEntity);
            return true;
        }catch (Exception e){
            return false;
        }
    }

    @Override
    public List<CourierScopeEntity> findAll() {
        return courierScopeRepository.findAll();
    }
}
