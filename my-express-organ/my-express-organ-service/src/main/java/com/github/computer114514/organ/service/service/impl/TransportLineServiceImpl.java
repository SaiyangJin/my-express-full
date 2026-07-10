package com.github.computer114514.organ.service.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.api.feign.TransportLineFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import com.github.computer114514.organ.domain.enums.TransportLineExceptionEnum;
import com.github.computer114514.organ.domain.enums.TransportLineTypeEnum;
import com.github.computer114514.organ.service.repository.OrganRepository;
import com.github.computer114514.organ.service.repository.TransportLineRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Repository;
import org.springframework.stereotype.Service;

@Service
public class TransportLineServiceImpl implements TransportLineFeign {
    @Resource
    private TransportLineRepository transportLineRepository;
    @Resource
    private OrganRepository organRepository;
    @Override
    public void createLine(TransportLineDTO transportLineDTO) {
        validateTransportLineDTO(transportLineDTO);
        transportLineRepository.createLine(transportLineDTO);
    }



    @Override
    public void updateLine(TransportLineDTO transportLineDTO) {
        validateTransportLineDTO(transportLineDTO);
        transportLineRepository.updateLine(transportLineDTO);

    }

    @Override
    public void deleteLine(Long firstBid, Long secondBid) {
        OrganDTO firstOrgan = organRepository.getByBid(firstBid);
        OrganDTO secondOrgan = organRepository.getByBid(secondBid);
        if(ObjectUtil.hasEmpty(firstOrgan,secondOrgan)){
            throw new MyException(TransportLineExceptionEnum.ORGAN_NOT_FOUND);
        }
        transportLineRepository.deleteLine(firstBid,secondBid);
    }


    @Override
    public BasePageVO<TransportLineDTO> getPageLine(BasePageRequestDTO basePageRequestDTO) {
        return transportLineRepository.getPageLine(basePageRequestDTO);
    }
    private void validateTransportLineDTO(TransportLineDTO transportLineDTO) {
        OrganDTO firstOrgan = organRepository.getByBid(transportLineDTO.getFirstId());
        OrganDTO secondOrgan = organRepository.getByBid(transportLineDTO.getSecondId());
        if(ObjectUtil.hasEmpty(firstOrgan,secondOrgan)){
            throw new MyException(TransportLineExceptionEnum.ORGAN_NOT_FOUND);
        }
        TransportLineTypeEnum transportLineTypeEnum = TransportLineTypeEnum.getByCode(transportLineDTO.getType());
        if(ObjectUtil.isEmpty(transportLineTypeEnum)){
            throw new MyException(TransportLineExceptionEnum.LINE_TYPE_NOT_FOUND);
        }
    }
}
