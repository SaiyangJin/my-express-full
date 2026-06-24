package com.github.computer114514.service.neo4j;

import com.github.computer114514.domian.entity.node.BaseNodeEntity;

import java.util.Arrays;
import java.util.List;

//基本的服务，提供各种各样的crud
public interface IService <T extends BaseNodeEntity> {
    T getByBid(Long id);

    //2,crud，save？
    Long deleteByBid(Long bid);

    //根据findAll
    List<T> findAll();

//    void createOrUpdate(T entity);

    //4,update节点,因为entity前端没有id之分，所以专门分离
    T update(T entity);

    //3,create节点
    T create(T entity);
}
