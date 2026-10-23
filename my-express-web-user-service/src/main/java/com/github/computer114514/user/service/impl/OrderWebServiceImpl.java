package com.github.computer114514.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.*;
import com.github.computer114514.oms.domain.enums.OrderExceptionEnum;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.user.service.OrderService;
import com.github.computer114514.user.vo.*;
import jakarta.annotation.Resource;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class OrderWebServiceImpl implements OrderService {
    @Resource
    private OrderFeign orderFeign;
    @Resource
    private HolderUtil<BaseInfoDTO> holderUtil;
    @Resource
    private TransportFeign transportFeign;
    @Resource
    private OrganFeign organFeign;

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
    public BasePageVO<OrderSimpleVO> getPage(OrderQueryTypeEnum type,OrderQueryRequestDTO orderQueryRequestDTO) {
        BasePageVO<OrderDTO> page = orderFeign.getPage(type,orderQueryRequestDTO);
        BasePageVO<OrderSimpleVO> orderSimpleVOBasePageVO = new BasePageVO<>();
        List<OrderDTO> list = page.getList();
        orderSimpleVOBasePageVO.setCount(page.getCount());
        orderSimpleVOBasePageVO.setList( list.stream().map(one -> BeanUtil.copyProperties(one, OrderSimpleVO.class)).toList());
        return orderSimpleVOBasePageVO;
    }

    @Override
    public OrderDetailVO getDetail(String orderId) {
        OrderDTO orderDTO=orderFeign.getDetail(orderId);
        return BeanUtil.copyProperties(orderDTO, OrderDetailVO.class);
    }

    @Override
    public CancelOrderVO cancelOrder(String orderId) {
        CancelOrderDTO cancelORderDTO=orderFeign.cancelOrder(orderId);
        return BeanUtil.copyProperties(cancelORderDTO, CancelOrderVO.class);
    }

    /**
     * 这查看物流方法很适合做缓存呀
     * @param orderId
     * @return
     */
    @Override
    @Cacheable(cacheNames = "track_cache",key = "#orderId")
    public TrackVO getTrack(String orderId) {
        //1,檢查一下,orderId是否屬於用戶
        OrderDTO orderDTO = orderFeign.getByOrderId(orderId);
        BaseInfoDTO baseInfoDTO = holderUtil.get();
        Long userId = baseInfoDTO.getId();

        if(ObjectUtil.notEqual(userId,orderDTO.getUserId())){
            throw new MyWebException(OrderExceptionEnum.ORDER_CHECK_UNAUTHORIZED);
        }
        //2,再查看軌跡
        RouteDTO routeDTO =transportFeign.getRouteByOrderId(orderId);
        if(ObjectUtil.isEmpty(routeDTO)){
            throw new MyWebException(OrderExceptionEnum.ORDER_NOT_PICKED);
        }
        //3,封装当前城市name和下一个城市name
        WayBillDTO waybillDTO=transportFeign.getWaybillByOrderId(orderId);
        OrganDTO curOrganDTO = organFeign.getById(waybillDTO.getCurrentOrganId());
        OrganDTO nextOrganDTO = organFeign.getById(waybillDTO.getNextOrganId());
        //组装返回
        TrackVO trackVO = new TrackVO();
        trackVO.setList(routeDTO.getPointList());
        trackVO.setOrderId(orderId);

        TrackCurrentInfoVO trackCurrentInfoVO = new TrackCurrentInfoVO();
        trackCurrentInfoVO.setCurCityName(curOrganDTO.getName());
        trackCurrentInfoVO.setNextCityName(nextOrganDTO.getName());
        trackCurrentInfoVO.setLongitude(curOrganDTO.getLongitude());
        trackCurrentInfoVO.setLatitude(curOrganDTO.getLatitude());

        trackVO.setStartCityName(orderDTO.getSenderCity());
        trackVO.setEndCityName(orderDTO.getReceiverCity());
        trackVO.setTrackCurrentInfoDTO(trackCurrentInfoVO);

        return trackVO;
    }
}
