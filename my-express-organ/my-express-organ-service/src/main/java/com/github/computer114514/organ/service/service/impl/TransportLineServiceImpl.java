package com.github.computer114514.organ.service.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.api.feign.TransportLineFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import com.github.computer114514.organ.domain.enums.OrganExceptionEnum;
import com.github.computer114514.organ.domain.enums.OrganTypeEnum;
import com.github.computer114514.organ.domain.enums.TransportLineExceptionEnum;
import com.github.computer114514.organ.domain.enums.TransportLineTypeEnum;
import com.github.computer114514.organ.service.repository.OrganRepository;
import com.github.computer114514.organ.service.repository.TransportLineRepository;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import static org.apache.ibatis.ognl.DynamicSubscript.first;

@Service
public class TransportLineServiceImpl implements TransportLineFeign {
    @Resource
    private TransportLineRepository transportLineRepository;
    @Resource
    private OrganRepository organRepository;
    @Override
    public void createLine(TransportLineDTO transportLineDTO) {
        //1,检查有没有这条路径
        if(hasLine(transportLineDTO.getFirstId(),transportLineDTO.getSecondId())){
           throw new MyException(TransportLineExceptionEnum.LINE_EXISTED);
        };
        //2，校验业务逻辑(存在与否，关系是否正确)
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
        if (!validateOrganRelationship(firstOrgan,secondOrgan)) {
            throw new MyException(TransportLineExceptionEnum.RELATIONSHIP_ERROR);
        }
        transportLineRepository.deleteLine(firstBid,secondBid);
    }

    @Override
    public BasePageVO<TransportLineDTO> getPageLine(BasePageRequestDTO basePageRequestDTO) {
        return transportLineRepository.getPageLine(basePageRequestDTO);
    }

    @Override
    public Boolean hasLine(Long firstBid, Long secondBid) {
        return transportLineRepository.hasLine(firstBid,secondBid);
    }

    public TransportLineDTO getOneLine(Long firstBid, Long secondBid){
        return transportLineRepository.getOneLine(firstBid,secondBid);
    }


    //验证机构有无问题的方法
    private void validateTransportLineDTO(TransportLineDTO transportLineDTO) {
        //机构id不能相同
        Long firstId = transportLineDTO.getFirstId();
        Long secondId = transportLineDTO.getSecondId();
        if(ObjectUtil.equal(firstId,secondId)){
            throw new MyException(TransportLineExceptionEnum.ORGAN_EQUAL);
        }
        //路线类型必须正确
        TransportLineTypeEnum transportLineTypeEnum = TransportLineTypeEnum.getByCode(transportLineDTO.getType());
        if(ObjectUtil.isEmpty(transportLineTypeEnum)){
            throw new MyException(TransportLineExceptionEnum.LINE_TYPE_NOT_FOUND);
        }
        //查询到对应的机构
        OrganDTO firstOrgan = organRepository.getByBid(firstId);
        OrganDTO secondOrgan = organRepository.getByBid(secondId);
        //机构不能不存在
        if(ObjectUtil.hasEmpty(firstOrgan,secondOrgan)){
            throw new MyException(TransportLineExceptionEnum.ORGAN_NOT_FOUND);
        }
        //接下来就是判断关系是否正确了
        if(!validateOrganRelationship(firstOrgan, secondOrgan)){
            throw new MyException(TransportLineExceptionEnum.RELATIONSHIP_ERROR);
        }
    }



    private boolean validateOrganRelationship(OrganDTO firstOrgan, OrganDTO secondOrgan){
        OrganTypeEnum firstOrganType = OrganTypeEnum.getByCode(firstOrgan.getType());
        OrganTypeEnum secondOrganType = OrganTypeEnum.getByCode(secondOrgan.getType());
        if(ObjectUtil.hasEmpty(firstOrganType,secondOrganType)){
            throw new MyException(OrganExceptionEnum.ORGAN_TYPE_ERROR);
        }
        if(firstOrganType.equals(OrganTypeEnum.OTC)){
            //1,如果是转运中心

            if(ObjectUtil.equal(secondOrgan.getParentId(),firstOrgan.getId())&&
                    ObjectUtil.equal(secondOrganType,OrganTypeEnum.TTC)){
                return true;
            }
            if(ObjectUtil.equal(secondOrganType,OrganTypeEnum.OTC)){
                return true;
            }
        } else if (firstOrganType.equals(OrganTypeEnum.TTC)) {
            if(ObjectUtil.equal(firstOrgan.getParentId(),secondOrgan.getId())&&
                    ObjectUtil.equal(secondOrganType,OrganTypeEnum.OTC)){
                return true;
            }
            if(ObjectUtil.equal(secondOrgan.getParentId(),firstOrgan.getId())&&
                    ObjectUtil.equal(secondOrganType,OrganTypeEnum.AGENCY)){
                return true;
            }
        }else if(firstOrganType.equals(OrganTypeEnum.AGENCY)){
            if(ObjectUtil.equal(firstOrgan.getParentId(),secondOrgan.getId())&&
                    ObjectUtil.equal(secondOrganType,OrganTypeEnum.TTC)){
                return true;
            }
        }
        return false;
    }

}
