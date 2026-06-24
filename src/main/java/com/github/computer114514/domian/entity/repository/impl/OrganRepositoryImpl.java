package com.github.computer114514.domian.entity.repository.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.computer114514.domian.entity.repository.OrganRepository;
import com.github.computer114514.dto.manager.organ.OrganDTO;
import com.github.computer114514.enums.OrganTypeEnum;
import jakarta.annotation.Resource;
import org.neo4j.driver.types.Node;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Map;
import java.util.Objects;
@Service
public class OrganRepositoryImpl implements OrganRepository {
    @Resource
    private Neo4jClient neo4jClient;
    @Override
    public OrganDTO getByBid(Long bid) {
        //1，编写cypher语句
        String cypher = StrUtil.format("match (n) where n.bid={} return n", bid);
//        executeCypher(cypher);
        //2,那oj客户端查询
        ArrayList<OrganDTO> list = ListUtil.toList(neo4jClient.query(cypher)
                //3,作为OrganDTO.class
                .fetchAs(OrganDTO.class)
                //4,手动翻译处理了
                .mappedBy((type, record) -> {
                    //得到节点对象properties
                    //一般都是先map化记录的
                    Node node = record.get("n").asNode();
//                OrganDTO organDTO = BeanUtil.copyProperties(map, OrganDTO.class);
                    OrganDTO organDTO = new OrganDTO();
                    organDTO.setName(node.get("name").asString());
                    organDTO.setLatitude(node.get("latitude").asDouble());
                    organDTO.setLongitude(node.get("longitude").asDouble());
                    if(node.containsKey("parentId")){
                        organDTO.setParentId(node.get("parentId").asLong());
                    }
                    organDTO.setId(node.get("bid").asLong());
                    //然后是标签了
                    Integer code = OrganTypeEnum.valueOf(ListUtil.toList(node.labels()).get(0)).getCode();
                    organDTO.setType(code);
                    return organDTO;
                }).all());
        return list.get(0);
    }

    @Override
    public Long delete(Long bid) {
        String cypher = "match (n) where n.bid=$bid detach DELETE n  return count(n)";
//        String cypher = StrUtil.format();
        return neo4jClient.query(cypher).bind(bid).to("bid").fetchAs(Long.class).one().orElse(0L);
    }
//    private void executeCypher(String cypher) {
//        //执行cypher
//    }
}
