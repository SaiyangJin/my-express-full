package com.github.computer114514.domian.entity.repository;

import com.github.computer114514.domian.entity.node.BaseNodeEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.repository.NoRepositoryBean;

//这个接口是通用父接口(看到T,ID泛型了没有，你需要子接口实现，然后才可以自动查询！)
//定义一些repo的公共方法（每个类型的节点都要使用的方法）--->下面才是特异的方法
@NoRepositoryBean
public interface BaseRepository<T extends BaseNodeEntity, ID> extends Neo4jRepository<T, ID> {
    //1,自定义基础方法，根据bid查询organ实体
    T getByBid(ID bid);

    //2,crud，save？
    Long deleteByBid(Long bid);



}
