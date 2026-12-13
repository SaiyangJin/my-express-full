package com.github.computer114514.organ.service.repository.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import com.baomidou.mybatisplus.core.toolkit.IdWorker;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import com.github.computer114514.organ.domain.dto.TransportLineTempDTO;
import com.github.computer114514.organ.service.repository.TransportLineRepository;
import jakarta.annotation.Resource;
import org.neo4j.driver.types.Path;
import org.neo4j.driver.types.Relationship;
import org.springframework.data.neo4j.core.Neo4jClient;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
@Repository
public class TransportLineRepositoryImpl  implements TransportLineRepository {
    @Resource
    private Neo4jClient neo4jClient;
    @Override
    public void createLine(TransportLineDTO transportLineDTO) {
        //1,处理数据
        //2,构建cypher
        String cypher = "match (n {bid:$firstId}) ,(m {bid:$secondId})\n" +
                "merge (n)-[p1:IN_LINE]->(m)\n" +
                "set p1.name=$name,p1.startId=$firstId,p1.endId=$secondId,p1.type=$type,p1.updateTime=$updateTime\n" +
                "merge (m)-[p2:OUT_LINE]->(n)\n" +
                "set p2.name=$name,p2.startId=$secondId,p2.endId=$firstId,p2.type=$type,p2.updateTime=$updateTime";
        //3,执行cypher，要处理返回逻辑？不需要这是创建。
        neo4jClient.query(cypher).bindAll(BeanUtil.beanToMap(transportLineDTO)).run();
    }

    @Override
    public void updateLine(TransportLineDTO transportLineDTO) {
        //处理数据
        //转化为map
        Map<String, Object> lineMap = BeanUtil.beanToMap(transportLineDTO);
        //处理
        transportLineDTO.setUpdateTime(System.currentTimeMillis());
        //因为dto和语法的字段不一样(dto是first和second方便创建，语法是start和end表示方向)，所以需要构建一个新的。
        TransportLineTempDTO transportLineTempDTO = BeanUtil.copyProperties(transportLineDTO, TransportLineTempDTO.class);
        transportLineTempDTO.setStartId(transportLineDTO.getFirstId());
        transportLineTempDTO.setEndId(transportLineDTO.getSecondId());
        String cypher = buildQueryCypher(lineMap);
        neo4jClient.query(cypher).bindAll(BeanUtil.beanToMap(transportLineDTO)).run();
    }

    @Override
    public void deleteLine(Long firstBid, Long secondBid) {
        String cypher = "match (n)-[p1]->(m) where n.bid=$secondId and m.bid=$firstId delete p1\n" +
                "with * match (m)-[p2]->(n)  delete p2";
        neo4jClient.query(cypher)
                .bind(firstBid).to("firstId")
                .bind(secondBid).to("secondId")
                .run();
    }

    private String buildQueryCypher(Map<String, Object> lineMap) {
        StringBuilder cypher= new StringBuilder(" match (n)-[p]->(m) where n.bid=$firstId and m.bid=$secondId set ");
        for ( String key: lineMap.keySet()) {
            cypher.append("p.").append(key).append(" =$").append(key).append(", ");
        }
        cypher.append("n.bid=$firstId return p");
        return cypher.toString();
    }

    @Override
    public BasePageVO<TransportLineDTO> getPageLine(BasePageRequestDTO basePageRequestDTO) {
        //1,编写cypher语句，orderby，skip，limit
        String cypher = "match ()-[p]->() order by  p.updateTime desc skip $skip limit $limit return p";
        //2,赋值上去
        Integer pageNum = basePageRequestDTO.getPageNum();
        Integer pageSize = basePageRequestDTO.getPageSize();
        List<TransportLineDTO> transportLineDTOList = neo4jClient.query(cypher)
                .bind((pageNum - 1) * pageSize).to("skip")
                .bind(pageSize).to("limit")
                .fetchAs(TransportLineDTO.class)
                .mappedBy((typeSystem, one) -> {
                    Relationship relationship = one.get("p").asRelationship();
                    long endId = relationship.get("endId").asLong();
                    long startId = relationship.get("startId").asLong();
                    String name = relationship.get("name").asString();
                    long updateTime = relationship.get("updateTime").asLong();
                    int type = relationship.get("type").asInt();
                    return TransportLineDTO.builder()
                            .name(name)
                            .firstId(startId)
                            .secondId(endId)
                            .type(type)
                            .updateTime(updateTime)
                            .build();
                }).all().stream().toList();
        //3,单独查询数据总数
        Long total = neo4jClient.query("match (n)-[p]->(m) return count(p)").fetchAs(Long.class).one().orElse(0L);
        BasePageVO<TransportLineDTO> transportLineDTOBasePageVO = new BasePageVO<>();
        transportLineDTOBasePageVO.setCount(total);
        transportLineDTOBasePageVO.setList(transportLineDTOList);
        return transportLineDTOBasePageVO;
    }
    public TransportLineDTO getOneLine(Long startId, Long endId) {
        //定义cypher语句
        String cypher = "match ()-[p]->() where p.startId=$startId and p.endId=$endId return p";
//        String cypher = "match ()-[p]->() where (p.startId=$startId and p.endId=$endId)or(p.startId=$endId and p.endId=$startId) return p";
        //
        return neo4jClient.query(cypher).bind(startId).to("startId")
                .bind(endId).to("endId")
                .fetchAs(TransportLineDTO.class)
                .mappedBy((typeSystem, one) -> {
                    Relationship relationship = one.get("p").asRelationship();
                    String name = relationship.get("name").asString();
                    long updateTime = relationship.get("updateTime").asLong();
                    int type = relationship.get("type").asInt();
                    return TransportLineDTO.builder()
                            .name(name)
                            .firstId(relationship.get("startId").asLong())
                            .secondId(relationship.get("endId").asLong())
                            .type(type)
                            .updateTime(updateTime)
                            .build();
                }).one().orElse(null);
    }

    public Boolean hasLine(Long firstBid, Long secondBid){
        String cypher = "match ()-[p]->() where (p.startId=$startId and p.endId=$endId)or(p.startId=$endId and p.endId=$startId) return p limit 1";
        return neo4jClient.query(cypher)
                .bind(firstBid).to("startId")
                .bind(secondBid).to("endId")
                .fetch()
                .one().isPresent();
    }
}
