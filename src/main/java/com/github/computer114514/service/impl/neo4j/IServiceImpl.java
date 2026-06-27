package com.github.computer114514.service.impl.neo4j;

import com.github.computer114514.domian.entity.neo4j.node.BaseNodeEntity;
import com.github.computer114514.mapper.neo4jRepository.BaseRepository;
import com.github.computer114514.service.neo4j.IService;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

/**
 * 提供调用各种类型repo的crud
 * @param <M>
 * @param <T>
 */
public class IServiceImpl<M extends BaseRepository<T,Long>,T extends BaseNodeEntity> implements IService<T> {
    @Autowired
    private M repository;

    @Override
    public T getByBid(Long id) {
        //根据bid查询的小方法。。。。
        return repository.getByBid(id);
    }

    @Override
    public Long deleteByBid(Long bid) {
        return repository.deleteByBid(bid);
    }


    @Override
    public List<T> findAll() {
        return repository.findAll();
    }

    @Override
    public T update(T entity) {
        Long bid = entity.getBid();
        //找到id
        T repositoryByBid = this.repository.getByBid(bid);
        if(repositoryByBid==null){
            return null;
        }
        entity.setId(repositoryByBid.getId());
        return this.repository.save(entity);
    }
    @Override
    public T create(T entity) {
        //设置id，保证是创建操作
        entity.setId(null);
        return repository.save(entity);
    }
}
