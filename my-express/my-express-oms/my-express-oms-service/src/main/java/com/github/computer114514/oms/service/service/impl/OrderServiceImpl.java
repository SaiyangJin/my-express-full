package com.github.computer114514.oms.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.PhoneUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.carriage.api.feign.CarriageFeign;
import com.github.computer114514.carriage.domain.dto.FreightRuleDTO;
import com.github.computer114514.carriage.domain.enums.FreightRuleTypeEnum;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.enums.AuthExceptionEnum;
import com.github.computer114514.common.enums.BaseException;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.GenerateIdUtil;

import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.*;
import com.github.computer114514.oms.domain.enums.OrderExceptionEnum;
import com.github.computer114514.oms.domain.enums.OrderQueryTypeEnum;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import com.github.computer114514.oms.service.entity.OrderEntity;
import com.github.computer114514.oms.service.mapper.OrderMapper;
import com.github.computer114514.oms.service.service.OrderService;
import com.github.computer114514.scope.api.feign.ScopeFeign;
import com.github.computer114514.scope.domain.dto.OrganScopeDTO;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.AmapGeoCodeResult;
import com.github.computer114514.transport.domain.enums.WaybillExceptionEnum;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, OrderEntity> implements OrderService {

    private final GenerateIdUtil generateIdUtil;
    private final TransportFeign transportFeign;
    private final ScopeFeign scopeFeign;
    private final CarriageFeign carriageFeign;
    private final HolderUtil<BaseInfoDTO> holderUtil;
    private final TestServiceImpl testService;
    private final OrderMessageOutboxService orderMessageOutboxService;
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 下单防抖 key 前缀，完整 key = order:submit:debounce:{userId}
     */
    private static final String ORDER_SUBMIT_DEBOUNCE_KEY = "order:submit:debounce:";

    /**
     * 同一用户两次下单的最小间隔（秒）
     */
    private static final long ORDER_SUBMIT_DEBOUNCE_SECONDS = 5;

    @Override
    public void orderSave(MailingSaveDTO mailingSaveDTO) {
        Long userId = mailingSaveDTO.getUserId();
        String debounceKey = ORDER_SUBMIT_DEBOUNCE_KEY + userId;
        Boolean acquired = null;
        try {
            //SET NX PX：同一用户 5 秒内只允许成功写入一次
            acquired = stringRedisTemplate.opsForValue()
                    .setIfAbsent(debounceKey, "1", Duration.ofSeconds(ORDER_SUBMIT_DEBOUNCE_SECONDS));
        } catch (Exception e) {
            //防抖只是保护措施，Redis 不可用时放行下单，避免影响主流程
            log.warn("下单防抖 Redis 异常，跳过防抖, userId={}", userId, e);
        }
        if (Boolean.FALSE.equals(acquired)) {
            throw new MyException("下单过于频繁，请5秒后再试");
        }
        try {
            doOrderSave(mailingSaveDTO);
        } catch (RuntimeException e) {
            //下单失败释放防抖键，允许用户修改后立即重试；成功则保留到 5 秒后自动过期
            if (Boolean.TRUE.equals(acquired)) {
                try {
                    stringRedisTemplate.delete(debounceKey);
                } catch (Exception ex) {
                    log.warn("下单失败后释放防抖键失败, userId={}", userId, ex);
                }
            }
            throw e;
        }
    }

    /**
     * 下单主逻辑
     */
    private void doOrderSave(MailingSaveDTO mailingSaveDTO) {
        //下单逻辑
        //1，检查参数格式
        String itemInfo = mailingSaveDTO.getItemInfo();
        String receiverName = mailingSaveDTO.getReceiverName();
        String receiverAddress = mailingSaveDTO.getReceiverAddress();
        String receiverPhone = mailingSaveDTO.getReceiverPhone();
        String senderName = mailingSaveDTO.getSenderName();
        String senderAddress = mailingSaveDTO.getSenderAddress();
        String senderPhone = mailingSaveDTO.getSenderPhone();
        Integer weight = mailingSaveDTO.getWeight();
        Integer volume = mailingSaveDTO.getVolume();
        Long userId = mailingSaveDTO.getUserId();


        //检查手机号
        if(!PhoneUtil.isMobile(senderPhone)||!PhoneUtil.isMobile(receiverPhone)){
            throw new MyWebException(AuthExceptionEnum.PHONE_ERROR);
        }
        //2，构建order对象
        //运用tinyid构建id
        String id = generateIdUtil.generateOrderId();
        //3,调用amap服务返回geoRes对象、
        AmapGeoCodeResult receiverGeoResult = transportFeign.geoCode(receiverAddress);
        AmapGeoCodeResult senderGeoResult = transportFeign.geoCode(senderAddress);
        double senderLatitude = senderGeoResult.getLatitude().doubleValue();
        double senderLongitude = senderGeoResult.getLongitude().doubleValue();
        double receiverLatitude = receiverGeoResult.getLatitude().doubleValue();
        double receiverLongitude = receiverGeoResult.getLongitude().doubleValue();


        //4，构建基础字段

        OrganScopeDTO senderOrgan = scopeFeign.getOrganByCoordinate(senderLongitude, senderLatitude);
        OrganScopeDTO receiverOrgan = scopeFeign.getOrganByCoordinate(receiverLongitude, receiverLatitude);
        if(ObjectUtil.isEmpty(senderOrgan)){
            throw new MyWebException(OrderExceptionEnum.SENDER_NOT_SERVICE);
        }
        if(ObjectUtil.isEmpty(receiverOrgan)){
            throw new MyWebException(OrderExceptionEnum.RECEIVER_NOT_SERVICE);
        }

        OrderEntity orderEntity = OrderEntity.builder().id(id)
                .status(OrderStatusEnum.CREATED)
                .senderPhone(senderPhone)
                .senderName(senderName)
                .senderAddress(senderAddress)
                .senderOrganId(senderOrgan.getId())
                .senderProvince(senderGeoResult.getProvince())
                .senderCity(senderGeoResult.getCity())
                .senderRegion(senderGeoResult.getDistrict())
                .senderLatitude(senderLatitude)
                .senderLongitude(senderLongitude)
                .receiverOrganId(receiverOrgan.getId())
                .receiverAddress(receiverAddress)
                .receiverProvince(receiverGeoResult.getProvince())
                .receiverCity(receiverGeoResult.getCity())
                .receiverRegion(receiverGeoResult.getDistrict())
                .receiverLatitude(receiverLatitude)
                .receiverLongitude(receiverLongitude)
                .receiverName(receiverName)
                .receiverPhone(receiverPhone)
                .estimateWeight(weight)
                .estimateVolume(volume)
                .userId(userId)
                .itemInfo(itemInfo).build();
        //3，存入成功，给运递员分发任务
        DispatchTaskMsgDTO dispatchTaskMsgDTO = DispatchTaskMsgDTO.builder()
                .address(senderAddress)
                .latitude(senderLatitude)
                .longitude(senderLongitude)
                .phone(senderPhone)
                .itemInfo(itemInfo)
                .name(senderName)
                .orderId(id)
                .taskType(CourierTaskTypeEnum.PICK_UP)
                .estimateWeight(weight)
                .estimateVolume(volume)
                .build();
        //保存订单并分发任务
        orderMessageOutboxService.saveOrderEntityAndDispatchMission(orderEntity,dispatchTaskMsgDTO);
    }

    @Override
    public void onPickUp(String orderId, Integer weight, Integer volume) {
        boolean updated = update(new LambdaUpdateWrapper<OrderEntity>()
                .eq(OrderEntity::getId, orderId)
                .eq(OrderEntity::getStatus, OrderStatusEnum.CREATED)
                .set(OrderEntity::getStatus, OrderStatusEnum.PROCESSING.getCode())
                .set(OrderEntity::getWeight, weight)
                .set(OrderEntity::getVolume, volume));
        if (updated) {
            log.info(" 更新订单状态成功!信息：订单号={}", orderId);
        } else {
            // MQ 至少一次投递，重复消息或订单不存在时直接忽略，保证消费幂等
            log.info(" 订单无需更新(不存在或已处理),订单号={}", orderId);
        }
    }

    @Override
    @Transactional
    public void setOrderStatusList(List<String> longs, OrderStatusEnum orderStatusEnum) {

        if(CollUtil.isEmpty(longs)){
            return ;
        }
        //制作 necessaryStatus
        OrderStatusEnum necessaryStatus = switch (orderStatusEnum) {
            case PROCESSING, USER_CANCELED -> OrderStatusEnum.CREATED;
            case TRANSPORTING -> OrderStatusEnum.PROCESSING;
            case COMPLETED -> OrderStatusEnum.TRANSPORTING;
            default -> throw new MyException("不能将运单状态设置为创建！");
        };

        boolean update = lambdaUpdate()
                .set(OrderEntity::getStatus, orderStatusEnum)
                .in(OrderEntity::getId, longs)
                .eq(OrderEntity::getStatus, necessaryStatus)
                .update();

        if (!update) {
            throw new MyException(OrderExceptionEnum.ORDER_STATUS_ERROR);
        }
    }

    @Override
    public Integer getPrice(GetPriceDTO getPriceDTO) {
        //终于到了逻辑部分了
        String endAddress = getPriceDTO.getEndAddress();
        String startAddress = getPriceDTO.getStartAddress();
        Integer weight = getPriceDTO.getWeight();
        Integer volume = getPriceDTO.getVolume();

        //----------------------------par1确认调度-----------------------------

        //最终方案
        FreightRuleTypeEnum freightRuleTypeEnum=null;

        //=================终点地址================
        AmapGeoCodeResult endResult = transportFeign.geoCode(endAddress);
        if(ObjectUtil.isEmpty(endResult)||ObjectUtil.isEmpty(endResult.getCity())
                ||ObjectUtil.isEmpty(endResult.getDistrict())||ObjectUtil.isEmpty(endResult.getProvince())){
            throw new MyException("系统错误!高德api出错!");
        }
        String endResultDistrict = endResult.getDistrict();
        String endResultCity = endResult.getCity();
        String endResultProvince = endResult.getProvince();
        //=================起点地址================
        AmapGeoCodeResult startResult = transportFeign.geoCode(startAddress);
        if(ObjectUtil.isEmpty(startResult)||ObjectUtil.isEmpty(startResult.getCity())
                ||ObjectUtil.isEmpty(startResult.getDistrict())||ObjectUtil.isEmpty(startResult.getProvince())){
            throw new MyException("系统错误!高德api出错!");
        }
        String startResultDistrict = startResult.getDistrict();
        String startResultCity = startResult.getCity();
        String startResultProvince = startResult.getProvince();

        if(ObjectUtil.equal(startResultDistrict,endResultDistrict)){
            freightRuleTypeEnum=FreightRuleTypeEnum.DISTRICT;
        }else if(ObjectUtil.equal(startResultCity,endResultCity)){
            freightRuleTypeEnum=FreightRuleTypeEnum.CITY;
        }else if(ObjectUtil.equal(startResultProvince,endResultProvince)){
            freightRuleTypeEnum=FreightRuleTypeEnum.PROVINCE;
        }else{
            freightRuleTypeEnum=FreightRuleTypeEnum.INTER_PROVINCE;
        }

        FreightRuleDTO freightRule = carriageFeign.getCarriage(freightRuleTypeEnum);

        if(ObjectUtil.isEmpty(freightRule)){
            throw new MyWebException(OrderExceptionEnum.SENDER_NOT_SERVICE);
        }
        //----------------------------par2计算实际重量-----------------------------
        Integer finalWeight=null;
        //要求所谓的轻抛系数算体积重量了。
        double volumeWeight = (double) volume / freightRule.getCoefficient();
        //volume是cm3，除轻抛是int，1000/6000=0?
        finalWeight= Math.max(weight, (int)Math.ceil(volumeWeight*1000));

        //----------------------------par3计算运费返回前端显示-----------------------------
        Integer firstPrice = freightRule.getFirstPrice();
        Integer firstWeight = freightRule.getFirstWeight();
        Integer additionalWeight = freightRule.getAdditionalWeight();
        Integer additionalPrice = freightRule.getAdditionalPrice();

        //测试@Async
        testService.sleep();

        if(finalWeight< firstWeight){
            return firstPrice;
        }else{
            int i =(int)Math.ceil( (double)(finalWeight - firstWeight) / additionalWeight);
            return firstPrice+ i *additionalPrice;
        }

    }


    @Override
    public BasePageVO<OrderDTO> getPage(OrderQueryTypeEnum type,OrderQueryRequestDTO orderQueryRequestDTO) {
        //获取到当前用户Id
        BaseInfoDTO baseInfoDTO = holderUtil.get();
        if(ObjectUtil.isEmpty(baseInfoDTO.getId())){
            throw new MyWebException(BaseException.TOKEN_VALID_FAILED);
        }
        Long id = baseInfoDTO.getId();
        //构建查询条件
        LambdaQueryWrapper<OrderEntity> lambdaQueryWrapper = new LambdaQueryWrapper<>();
        lambdaQueryWrapper.eq(OrderEntity::getUserId,id);
        if(ObjectUtil.equal(type,OrderQueryTypeEnum.UNSEND)){
            lambdaQueryWrapper.eq(OrderEntity::getStatus,OrderStatusEnum.CREATED);
        }else if(ObjectUtil.equal(type,OrderQueryTypeEnum.ALREADY_SEND)){
            //因为or和and，and优先级更高，所以需要括号让or正确生效
            lambdaQueryWrapper.and(wrapper->{
                wrapper.eq(OrderEntity::getStatus,OrderStatusEnum.PROCESSING)
                        .or().eq(OrderEntity::getStatus,OrderStatusEnum.TRANSPORTING);
            });
        }else if(ObjectUtil.equal(type,OrderQueryTypeEnum.CANCELED)){
            lambdaQueryWrapper.eq(OrderEntity::getStatus,OrderStatusEnum.USER_CANCELED);
        }
        //分页逻辑
        Integer pageNum = orderQueryRequestDTO.getPageNum();
        Integer pageSize = orderQueryRequestDTO.getPageSize();
        Page<OrderEntity> orderEntityPage = new Page<>(pageNum, pageSize);
        Page<OrderEntity> page = page(orderEntityPage, lambdaQueryWrapper);
        //封装返回
        List<OrderDTO> list = page.getRecords().stream().map(one -> BeanUtil.copyProperties(one, OrderDTO.class)).toList();
        BasePageVO<OrderDTO> orderDTOBasePageVO = new BasePageVO<>();
        orderDTOBasePageVO.setList(list);
        orderDTOBasePageVO.setCount(page.getTotal());
        return orderDTOBasePageVO;
    }

    @Override
    public OrderDTO getDetail(String orderId) {
        OrderDTO byOrderId = getByOrderId(orderId);
        return BeanUtil.copyProperties(byOrderId, OrderDTO.class);
    }

    @Override
    public CancelOrderDTO cancelOrder(String orderId) {
//        判断订单号正确性，太经典了。
        OrderDTO orderDTO = getByOrderId(orderId);
        if(ObjectUtil.isEmpty(orderDTO)){
            throw new MyWebException(OrderExceptionEnum.ORDER_NOT_FOUND);
        }
//        然后看看状态，如果是1，直接取消，返回成功。
        CancelOrderDTO cancelOrderDTO = new CancelOrderDTO();
        OrderStatusEnum status = orderDTO.getStatus();
        if(ObjectUtil.equals(status,OrderStatusEnum.CREATED)){
            cancelOrderDTO.setMsg("已成功取消!将退款至您的账户");
            lambdaUpdate().eq(OrderEntity::getId,orderId)
                    .set(OrderEntity::getStatus,OrderStatusEnum.USER_CANCELED)
                    .set(OrderEntity::getCancelTime, LocalDateTime.now())
                    .update();
        }else if(ObjectUtil.equals(status,OrderStatusEnum.PROCESSING)){
//        TODO 如果是2，返回通知了快递员，等通知。
            cancelOrderDTO.setMsg("已通知快遞員拦截!拦截成功将退款至您的账户");
        }else if(ObjectUtil.equals(status,OrderStatusEnum.TRANSPORTING)){
            cancelOrderDTO.setMsg("抱歉！无法退款，正在转运中");
        }else if(ObjectUtil.equals(status,OrderStatusEnum.USER_CANCELED)){
            //        如果订单是正在退回，通知前端不要急，已经拦截了。
            cancelOrderDTO.setMsg("已确认取消,勿重复点击!");
        }
        return cancelOrderDTO;
    }

    @Override
    public List<OrderDTO> getBatch(List<String> orderIdList) {
        return lambdaQuery().in(OrderEntity::getId, orderIdList).list().stream().map(this::toDTO).toList();
    }


    @Override
    @Transactional
    public void setOrderStatus(String orderId, OrderStatusEnum orderStatusEnum) {
        lambdaUpdate()
                .set(OrderEntity::getStatus,orderStatusEnum)
                .eq(OrderEntity::getId,orderId)
                .update();
    }

    @Override
    public OrderDTO getByOrderId(String orderId) {
        return toDTO(getById(orderId)) ;
    }


    public OrderDTO toDTO(OrderEntity orderEntity){
        return BeanUtil.copyProperties(orderEntity, OrderDTO.class);
    }

    public OrderDTO getPrice(OrderEntity orderEntity){
        return BeanUtil.copyProperties(orderEntity, OrderDTO.class);
    }

}
