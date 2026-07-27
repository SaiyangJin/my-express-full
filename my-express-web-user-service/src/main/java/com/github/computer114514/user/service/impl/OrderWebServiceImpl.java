package com.github.computer114514.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.GetPriceDTO;
import com.github.computer114514.oms.domain.dto.MailingSaveDTO;
import com.github.computer114514.user.service.OrderService;
import com.github.computer114514.user.vo.GetPriceVO;
import com.github.computer114514.user.vo.MailingSaveVO;
import com.github.computer114514.user.vo.PriceVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class OrderWebServiceImpl implements OrderService {
    @Resource
    private OrderFeign orderFeign;

    @Override
    public void mailingSave(MailingSaveVO mailingSaveVO) {
        MailingSaveDTO mailingSaveDTO = BeanUtil.copyProperties(mailingSaveVO, MailingSaveDTO.class);
        orderFeign.save(mailingSaveDTO);


    }

    @Override
    public PriceVO getPrice(GetPriceVO getPriceVO) {
        GetPriceDTO getPriceDTO = BeanUtil.copyProperties(getPriceVO, GetPriceDTO.class);
        Integer price = orderFeign.getPrice(getPriceDTO);
        return new PriceVO(price);
    }
}
