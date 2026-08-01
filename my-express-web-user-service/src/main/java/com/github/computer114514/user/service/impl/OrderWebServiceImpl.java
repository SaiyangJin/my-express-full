package com.github.computer114514.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.CancelOrderDTO;
import com.github.computer114514.oms.domain.dto.GetPriceDTO;
import com.github.computer114514.oms.domain.dto.MailingSaveDTO;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.oms.domain.enums.OrderExceptionEnum;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.user.service.OrderService;
import com.github.computer114514.user.vo.*;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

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

    @Override
    public List<OrderSimpleVO> getPage(OrderQueryTypeEnum type) {
        List<OrderDTO> page = orderFeign.getPage(type);
        return page.stream().map(one -> BeanUtil.copyProperties(one, OrderSimpleVO.class)).toList();
    }

    @Override
    public OrderDetailVO getDeatil(String orderId) {
        OrderDTO orderDTO=orderFeign.getDetail(orderId);
        return BeanUtil.copyProperties(orderDTO, OrderDetailVO.class);
    }

    @Override
    public CancelOrderVO cancelOrder(String orderId) {
        CancelOrderDTO cancelORderDTO=orderFeign.cancelOrder(orderId);
        return BeanUtil.copyProperties(cancelORderDTO, CancelOrderVO.class);
    }
}
