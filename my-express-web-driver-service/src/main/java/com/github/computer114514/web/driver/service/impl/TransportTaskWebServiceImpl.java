package com.github.computer114514.web.driver.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.driver.api.feign.TransportTaskFeign;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.domain.enums.DriverQueryTypeEnum;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.web.driver.service.TransportTaskService;
import com.github.computer114514.web.driver.vo.TransportTaskVO;
import com.github.computer114514.web.manager.vo.organ.OrganVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Service
public class TransportTaskWebServiceImpl implements TransportTaskService {
    @Resource
    private TransportTaskFeign transportTaskFeign;
    @Resource
    private OrganFeign organFeign;

    @Override
    public BasePageVO<TransportTaskVO> getPage(Integer pageNum, Integer pageSize, DriverQueryTypeEnum driverQueryTypeEnum) {

        //分页查询数据
        BasePageDTO<TransportTaskDTO> basePageDTO=transportTaskFeign.getPage(pageNum,pageSize,driverQueryTypeEnum);
        //封装vo
        List<TransportTaskVO> list = basePageDTO.getList().stream().map(one -> {
            TransportTaskVO transportTaskVO = BeanUtil.copyProperties(one, TransportTaskVO.class);
            //封裝startOrganVO
            transportTaskVO.setStartOrganVO(BeanUtil.copyProperties(organFeign.getById(one.getStartId()), OrganVO.class));
            //封裝endOrganVO
            transportTaskVO.setEndOrganVO(BeanUtil.copyProperties(organFeign.getById(one.getEndId()), OrganVO.class));
            //返回
            return transportTaskVO;
        }).toList();
        //封装返回值
        BasePageVO<TransportTaskVO> transportTaskDTOBasePageVO = new BasePageVO<>();
        transportTaskDTOBasePageVO.setList(list);
        transportTaskDTOBasePageVO.setCount((long) list.size());
        return transportTaskDTOBasePageVO;
    }
}
