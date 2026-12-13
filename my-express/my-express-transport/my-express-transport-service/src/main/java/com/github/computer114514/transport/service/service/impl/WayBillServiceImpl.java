package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.OrderFieldInfo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.oms.domain.enums.OrderStatusEnum;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.transport.domain.enums.WaybillExceptionEnum;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import com.github.computer114514.transport.service.entity.WaybillEntity;
import com.github.computer114514.transport.service.entity.route.RouteEntity;
import com.github.computer114514.transport.service.mapper.WayBillMapper;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.service.service.RouteService;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_ROUTE_KEY;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_EXCHANGE;
import static com.github.computer114514.transport.domain.enums.WaybillExceptionEnum.PARAMS_ERROR;

@Service
@Transactional
@Slf4j
@RequiredArgsConstructor
public class WayBillServiceImpl extends ServiceImpl<WayBillMapper, WaybillEntity> implements WayBillService {
    private final OrganFeign organFeign;
    private final OrderFeign orderFeign;
    private final RedisTemplate<String,Object> redisTemplate;
    private final RouteService routeService;
    private final RabbitTemplate rabbitTemplate;

    private static final String  FREIGHT_PREFIX="freight:";
    private static final String FREIGHT_A2B_KEYS = "freight_A2B_keys";

    @Override
    public void generateWaybillByRoute(RouteDTO routeDTO) {
        String orderId = routeDTO.getOrderId();
        //防止两次创建运单。幂等性校验
        WaybillEntity one = lambdaQuery().eq(WaybillEntity::getOrderId, orderId).eq(WaybillEntity::getStatus, WaybillStatusEnum.CREATED).one();
        if(ObjectUtil.isNotEmpty(one)){
            throw new MyException("运单已经创建!");
        }

        Long endBid = routeDTO.getEndId();
        Long startBid = routeDTO.getStartId();
        List<CoordinateDTO> pointList = routeDTO.getPointList();
        OrderDTO orderDTO = orderFeign.getByOrderId(orderId);
        if(ObjectUtil.isEmpty(orderDTO)){
            throw new MyException("订单找不到!");
        }
        //1,判断起点终点是否一致
        String itemInfo = orderDTO.getItemInfo();
        if(ObjectUtil.equal(startBid,endBid)){
            DispatchTaskMsgDTO dispatchTaskMsgDTO = DispatchTaskMsgDTO.builder()
                    .address(orderDTO.getReceiverAddress())
                    .latitude(orderDTO.getReceiverLatitude())
                    .longitude(orderDTO.getReceiverLongitude())
                    .phone(orderDTO.getReceiverPhone())
                    .itemInfo(itemInfo)
                    .name(orderDTO.getReceiverName())
                    .orderId(orderDTO.getId())
                    .taskType(CourierTaskTypeEnum.PICK_UP)
                    .estimateWeight(orderDTO.getWeight())
                    .estimateVolume(orderDTO.getVolume())
                    .build();
            rabbitTemplate.convertAndSend(COURIER_TASK_EXCHANGE,COURIER_TASK_CREATE_ROUTE_KEY,dispatchTaskMsgDTO);

            return ;
        }
        // （任务dto:name,orderId,phone,address,itemInfo,longitude,latitude,taskType）
        //3,如果不一致，那就依照点列表生成一份运单。
        OrganDTO nextorganDTO=organFeign.getByCoordinate(pointList.get(1).getLongitude(),pointList.get(1).getLatitude());
        WaybillEntity waybillEntity = WaybillEntity.builder()
                .endOrganId(endBid)
                .startOrganId(startBid)
                .nextOrganId(nextorganDTO.getId())
                .currentOrganId(startBid)
                .orderId(orderId)
                .weight(orderDTO.getWeight())
                .volume(orderDTO.getVolume())
                .status(WaybillStatusEnum.CREATED)
                .build();
        //幂等性校验
        save(waybillEntity);
        log.info("起点站为:{},终点站为:{}的运单创建成功",startBid,endBid);

        //4,然后再把货物数据存入redis数据库
        Integer weight = waybillEntity.getWeight();
        Integer volume = waybillEntity.getVolume();
        FreightDTO freightDTO = new FreightDTO(waybillEntity.getId(), weight, volume, itemInfo);
        //取件完成，路线规划完之后，开始放入redis
        //先存入key于维护的set中，方便取出
        String key = FREIGHT_PREFIX + waybillEntity.getCurrentOrganId() + ":" + waybillEntity.getNextOrganId();
        redisTemplate.opsForSet().add(FREIGHT_A2B_KEYS,key);
        //再把货物存进对应的list
        redisTemplate.opsForList()
                .leftPush(key,freightDTO);

        log.info("重量为:{}.体积为:{}的物品放入Redis成功",weight,volume);

    }

    @Override
    public WayBillDTO getWaybillById(Long waybillId) {
        return BeanUtil.copyProperties(lambdaQuery().eq(WaybillEntity::getId, waybillId).one(), WayBillDTO.class);
    }

    @Override
    public boolean has(long waybillId) {
        return lambdaQuery().eq(WaybillEntity::getId, waybillId).count() > 0;
    }

    @Override
    public void onArrive(Long organId, Long waybillId) {
        //=============================1,校验参数正确性==========================
        if(ObjectUtil.hasEmpty(organId,waybillId)) {
            throw new MyWebException(PARAMS_ERROR);
        }
        OrganDTO organDTO = organFeign.getById(organId);
        if(ObjectUtil.isEmpty(organDTO)){
            throw new MyWebException(WaybillExceptionEnum.ORGAN_NOT_FOUND);
        }
        WayBillDTO wayBillDTO = getWaybillById(waybillId);
        if(ObjectUtil.isEmpty(wayBillDTO)){
            throw new MyWebException(WaybillExceptionEnum.WAYBILL_NOT_FOUND);
        }
        if(ObjectUtil.notEqual(wayBillDTO.getStatus(),WaybillStatusEnum.IN_TRANSIT))
        {
            throw new MyException("系统错误,运单状态不为运输中便到站!");
        }
        //===============================2,寻找运单路线============================
        Long curOrganId=organId;
        Long nextOrganId=null;
        String orderId = wayBillDTO.getOrderId();
        RouteDTO routeDTO=routeService.getRouteByOrderId(orderId);
        if(ObjectUtil.isEmpty(routeDTO)){
            throw new MyException("订单没有路线!");
        }
        List<Long> organIdList = routeDTO.getOrganIdList();
        for (int i = 0; i < organIdList.size(); i++) {
            if(ObjectUtil.equal(organIdList.get(i),organId)){
                //发现了机构id相同的，找下一个。
                if(i==organIdList.size()-1){
                    nextOrganId=curOrganId;
                    break;
                }
                nextOrganId=organIdList.get(i+1);
                break;
            }
        }
        if(ObjectUtil.isEmpty(nextOrganId)){
            //如果找不到，说明系统出问题了
            throw new MyException("找不到下一个机构！");
        }
        //===============================3,更新===================================
        LambdaUpdateWrapper<WaybillEntity> lambdaUpdateWrapper = new LambdaUpdateWrapper<WaybillEntity>().eq(WaybillEntity::getId, waybillId)
                .set(WaybillEntity::getCurrentOrganId, curOrganId)
                .set(WaybillEntity::getNextOrganId, nextOrganId);
        if(ObjectUtil.equal(curOrganId,nextOrganId)){
            lambdaUpdateWrapper.set(WaybillEntity::getStatus,WaybillStatusEnum.ARRIVED_END);
        }else{
            lambdaUpdateWrapper.set(WaybillEntity::getStatus,WaybillStatusEnum.ARRIVED_NODE);
        }
        update(lambdaUpdateWrapper);
    }

    @Override
    public void onArriveList(List<Long> waybillIdList, Long organId) {
        if (CollUtil.isEmpty(waybillIdList)) {
            return;
        }
        if (ObjectUtil.isEmpty(organId) || waybillIdList.stream().anyMatch(ObjectUtil::isEmpty)) {
            throw new MyWebException(PARAMS_ERROR);
        }

        //1,机构只查一次
        OrganDTO organDTO = organFeign.getById(organId);
        if (ObjectUtil.isEmpty(organDTO)) {
            throw new MyWebException(WaybillExceptionEnum.ORGAN_NOT_FOUND);
        }

        //2,运单批量查一次
        List<Long> distinctIds = waybillIdList.stream().distinct().toList();
        List<WayBillDTO> waybills = getBatch(distinctIds);
        Map<Long, WayBillDTO> waybillMap = new HashMap<>();
        for (WayBillDTO waybill : waybills) {
            waybillMap.put(waybill.getId(), waybill);
        }

        //3,路线按 orderId 缓存，同一订单只查一次
        Map<String, RouteDTO> routeCache = new HashMap<>();
        List<WaybillEntity> updateList = new ArrayList<>(distinctIds.size());

        for (Long waybillId : distinctIds) {
            WayBillDTO wayBillDTO = waybillMap.get(waybillId);
            if (ObjectUtil.isEmpty(wayBillDTO)) {
                throw new MyWebException(WaybillExceptionEnum.WAYBILL_NOT_FOUND);
            }
            if (ObjectUtil.notEqual(wayBillDTO.getStatus(), WaybillStatusEnum.IN_TRANSIT)) {
                throw new MyException("运单状态不为运输中便到站!");
            }

            RouteDTO routeDTO = routeCache.computeIfAbsent(
                    wayBillDTO.getOrderId(), routeService::getRouteByOrderId);
            if (ObjectUtil.isEmpty(routeDTO)) {
                throw new MyException("订单没有路线!");
            }

            Long nextOrganId = findNextOrganId(routeDTO, organId);
            if (ObjectUtil.isEmpty(nextOrganId)) {
                throw new MyException("系统错误,找不到下一个机构！");
            }

            WaybillEntity updateEntity = WaybillEntity.builder()
                    .id(waybillId)
                    .currentOrganId(organId)
                    .nextOrganId(nextOrganId)
                    .status(ObjectUtil.equal(organId, nextOrganId)
                            ? WaybillStatusEnum.ARRIVED_END
                            : WaybillStatusEnum.ARRIVED_NODE)
                    .build();
            updateList.add(updateEntity);
        }

        //4,批量更新，避免 N 次 update
        if (CollUtil.isNotEmpty(updateList)) {
            updateBatchById(updateList);
        }
    }

    /**
     * 从路线中找出当前机构的下一个机构
     */
    private Long findNextOrganId(RouteDTO routeDTO, Long organId) {
        List<Long> organIdList = routeDTO.getOrganIdList();
        if (CollUtil.isEmpty(organIdList)) {
            return null;
        }
        for (int i = 0; i < organIdList.size(); i++) {
            if (ObjectUtil.equal(organIdList.get(i), organId)) {
                if (i == organIdList.size() - 1) {
                    return organId;
                }
                return organIdList.get(i + 1);
            }
        }
        return null;
    }




    @Override
    public void setWaybillStatusList(List<Long> list, WaybillStatusEnum waybillStatusEnum) {
        //因为MP的In，如果list传null会直接对全表更新非常危险，而传空列表会拼贴出in()报错，太逊了这个In
        if(CollUtil.isEmpty(list)){
            return;
        }

        //把list中运单状态更新
        lambdaUpdate()
                .set(WaybillEntity::getStatus,waybillStatusEnum)
                .in(WaybillEntity::getId,list)
                .update();
        //把对应订单的状态更新
        //先找到对应的id列表
        List<WaybillEntity> waybillEntities = listByIds(list);
        List<String> longs = waybillEntities.stream().map(WaybillEntity::getOrderId).toList();
        //调用方法更新
        orderFeign.setOrderStatusList(longs, OrderStatusEnum.TRANSPORTING);
    }

    @Override
    public WayBillDTO getWaybillByOrderId(String orderId) {
        return BeanUtil.copyProperties(lambdaQuery().eq(WaybillEntity::getOrderId, orderId).one(), WayBillDTO.class);
    }

    @Override
    public List<WayBillDTO> getBatch(List<Long> waybillIdList) {
        if(ObjectUtil.isEmpty(waybillIdList)){
            return ListUtil.empty();
        }
        return lambdaQuery().in(WaybillEntity::getId, waybillIdList).list().stream()
                .map(one->BeanUtil.copyProperties(one,WayBillDTO.class))
                .toList();
    }

    @Override
    public List<WayBillDTO> getWayBillListByTaskId(Long taskId) {
        if (ObjectUtil.isEmpty(taskId)) {
            return ListUtil.empty();
        }
        return baseMapper.selectByTaskId(taskId).stream()
                .map(one -> BeanUtil.copyProperties(one, WayBillDTO.class))
                .toList();
    }

    @Override
    public List<WayBillDTO> getWayBillListByIds(List<Long> wayBillIdList) {
        return lambdaQuery().in(WaybillEntity::getId, wayBillIdList).list().stream()
                .map(one->BeanUtil.copyProperties(one,WayBillDTO.class))
                .toList();
    }
    //多表联查如何实现？（同服务）
    @Override
    public String getTaskIdByWaybillId(Long waybillId) {
        //调用taskwaybillmapper的自定义
        return "";
    }


}
