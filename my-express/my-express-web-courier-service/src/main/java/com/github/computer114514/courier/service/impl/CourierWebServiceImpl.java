package com.github.computer114514.courier.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.courier.domain.dto.login.CourierLoginRequestDTO;
import com.github.computer114514.courier.domain.dto.login.CourierLoginResponseDTO;
import com.github.computer114514.courier.service.CourierService;
import com.github.computer114514.courier.vo.CourierBaseInfoVO;
import com.github.computer114514.courier.vo.CourierBaseLoginVO;
import com.github.computer114514.courier.vo.CourierLoginRequestVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class CourierWebServiceImpl implements CourierService {
    @Resource
    private CourierFeign courierFeign;
    @Override
    public CourierBaseLoginVO login(CourierLoginRequestVO courierLoginRequestVO) {
        //1,转换数据对象
        CourierLoginRequestDTO courierLoginRequestDTO = BeanUtil.copyProperties(courierLoginRequestVO, CourierLoginRequestDTO.class);

        //2,调用 CourierFeign 的 login 方法
        CourierLoginResponseDTO courierLoginResponseDTO = courierFeign.login(courierLoginRequestDTO);

        //3,封装VO，返回
        CourierBaseLoginVO courierLoginVO = new CourierBaseLoginVO();
        courierLoginVO.setToken(courierLoginResponseDTO.getToken());
        CourierBaseInfoVO courierBaseInfoVO = BeanUtil.copyProperties(courierLoginResponseDTO.getInfoVO(), CourierBaseInfoVO.class);
        courierLoginVO.setInfoVO(courierBaseInfoVO);
        courierLoginVO.setToken(courierLoginResponseDTO.getToken());

        return courierLoginVO;
    }

}
