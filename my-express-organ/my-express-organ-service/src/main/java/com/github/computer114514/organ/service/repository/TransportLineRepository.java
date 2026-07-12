package com.github.computer114514.organ.service.repository;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import com.github.computer114514.organ.service.entity.neo4j.line.TransportLineEntity;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.repository.NoRepositoryBean;
import org.springframework.stereotype.Repository;


public interface TransportLineRepository  {
    void createLine(TransportLineDTO transportLineDTO);

    void updateLine(TransportLineDTO transportLineDTO);

    void deleteLine(Long firstBid, Long secondBid);

    BasePageVO<TransportLineDTO> getPageLine(BasePageRequestDTO basePageRequestDTO);

    TransportLineDTO getOneLine(Long firstBid, Long secondBid);

    Boolean hasLine(Long firstBid, Long secondBid);
}
