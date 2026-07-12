package com.github.computer114514.web.manager.service.impl.line;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.api.feign.TransportLineFeign;
import com.github.computer114514.organ.domain.dto.TransportLineDTO;
import com.github.computer114514.web.manager.service.line.LineService;
import com.github.computer114514.web.manager.vo.line.TransportLineShowVO;
import com.github.computer114514.web.manager.vo.line.TransportLineVO;
import com.github.computer114514.web.manager.vo.organ.OrganInfoVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class LineServiceImpl implements LineService {
    @Resource
    private TransportLineFeign transportLineFeign;
    @Resource
    private OrganFeign organFeign;
    @Override
    public BasePageVO<TransportLineShowVO> getLinePageList(BasePageRequestDTO basePageRequestDTO) {
        BasePageVO<TransportLineDTO> transportLineFeignPageLine = transportLineFeign.getPageLine(basePageRequestDTO);


        BasePageVO<TransportLineShowVO> transportLineVOBasePageVO = new BasePageVO<>();
        transportLineVOBasePageVO.setCount(transportLineFeignPageLine.getCount());
        transportLineVOBasePageVO.setList(transportLineFeignPageLine.getList()
                .stream().map(one->{
                    TransportLineShowVO transportLineShowVO = BeanUtil.copyProperties(one, TransportLineShowVO.class);
                    transportLineShowVO.setFirstOrgan(BeanUtil.copyProperties(organFeign
                            .getById(one.getFirstId()), OrganInfoVO.class));
                    transportLineShowVO.setSecondOrgan(BeanUtil.copyProperties(organFeign
                            .getById(one.getSecondId()), OrganInfoVO.class));
                    return transportLineShowVO;
                }).toList());

        return transportLineVOBasePageVO;
    }

    @Override
    public void updateCourier(TransportLineVO transportLineVO) {
        TransportLineDTO transportLineDTO = BeanUtil.copyProperties(transportLineVO, TransportLineDTO.class);
        transportLineFeign.updateLine(transportLineDTO);
    }

    @Override
    public void delete(Long firstBid, Long secondBid) {
        transportLineFeign.deleteLine(firstBid,secondBid);
    }

    @Override
    public void create(TransportLineVO transportLineVO) {
        TransportLineDTO transportLineDTO = BeanUtil.copyProperties(transportLineVO, TransportLineDTO.class);
        //小心updateTime！
        transportLineDTO.setUpdateTime(System.currentTimeMillis());
        transportLineFeign.createLine(transportLineDTO);

    }
}
