package com.github.computer114514.web.manager.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.base.api.feign.TruckFeign;
import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.web.manager.service.TruckWebService;
import com.github.computer114514.web.manager.vo.organ.OrganInfoVO;
import com.github.computer114514.web.manager.vo.truck.TruckCreateVO;
import com.github.computer114514.web.manager.vo.truck.TruckUpdateVO;
import com.github.computer114514.web.manager.vo.truck.TruckVO;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TruckWebServiceImpl implements TruckWebService {
    @Autowired
    private TruckFeign truckFeign;
    @Resource
    private OrganFeign organFeign;
    @Override
    public BasePageVO<TruckVO> getTruckPage(BasePageRequestDTO basePageRequestDTO) {
        BasePageDTO<TruckDTO> truck = truckFeign.getTruck(basePageRequestDTO);
        //封装返回
        BasePageVO<TruckVO> truckVOBasePageVO = new BasePageVO<>();
        truckVOBasePageVO.setCount(truck.getCount());
        List<TruckVO> list = truck.getList().stream().map(one -> {
            TruckVO truckVO = BeanUtil.copyProperties(one, TruckVO.class);

            Long organId = one.getOrganId();
            OrganDTO organDTO = organFeign.getById(organId);

            OrganInfoVO organInfoVO = new OrganInfoVO();
            organInfoVO.setName(organDTO.getName());
            organInfoVO.setId(organId);
            organInfoVO.setCoordinate(organDTO.getLongitude()+","+organDTO.getLatitude());

            truckVO.setOrganInfoVO(organInfoVO);

            return truckVO;
        }).toList();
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

    @Override
    public void bindCourier2Truck(Long truckId, Long courierId) {
        truckFeign.bindCourier2Truck(truckId,courierId);
    }
}
