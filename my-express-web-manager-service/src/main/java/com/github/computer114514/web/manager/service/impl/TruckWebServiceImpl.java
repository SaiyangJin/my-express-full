package com.github.computer114514.web.manager.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.base.api.feign.TruckFeign;
import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.web.manager.service.TruckWebService;
import com.github.computer114514.web.manager.vo.truck.TruckCreateVO;
import com.github.computer114514.web.manager.vo.truck.TruckUpdateVO;
import com.github.computer114514.web.manager.vo.truck.TruckVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TruckWebServiceImpl implements TruckWebService {
    @Resource
    private TruckFeign truckFeign;
    @Override
    public BasePageVO<TruckVO> getTruckPage(BasePageRequestDTO basePageRequestDTO) {
        BasePageDTO<TruckDTO> truck = truckFeign.getTruck(basePageRequestDTO);
        //封装返回
        BasePageVO<TruckVO> truckVOBasePageVO = new BasePageVO<>();
        truckVOBasePageVO.setCount(truck.getCount());
        List<TruckVO> list = truck.getList().stream().map(one -> BeanUtil.copyProperties(one, TruckVO.class)).toList();
        truckVOBasePageVO.setList(list);
        return truckVOBasePageVO;
    }

    @Override
    public void create(TruckCreateVO truckCreateVO) {
        TruckDTO truckDTO = BeanUtil.copyProperties(truckCreateVO, TruckDTO.class);
        truckFeign.createTruck(truckDTO);
    }

    @Override
    public void updateCourier(TruckUpdateVO driverUpdateVO) {
        TruckDTO truckDTO = BeanUtil.copyProperties(driverUpdateVO, TruckDTO.class);
        truckFeign.updateTruck(truckDTO);
    }

    @Override
    public void delete(Long id) {
        truckFeign.deleteTruck(id);
    }
}
