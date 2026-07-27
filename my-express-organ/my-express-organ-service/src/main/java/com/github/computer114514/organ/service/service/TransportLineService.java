package com.github.computer114514.organ.service.service;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;

public interface TransportLineService {
    void createLine(TransportLineDTO transportLineDTO);

    void updateLine(TransportLineDTO transportLineDTO);

    void deleteLine(Long firstBid,Long secondBid);

    BasePageVO<TransportLineDTO> getPageLine(BasePageRequestDTO basePageRequestDTO);

    Boolean hasLine(Long firstBid, Long secondBid);

    TransportLineDTO getOneLine(Long firstBid, Long secondBid);
}
