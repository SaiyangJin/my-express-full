package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.constant.OutboxConstant;
import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.rabbit.CacheRemoveMsgDTO;
import com.github.computer114514.common.service.OutboxService;
import com.github.computer114514.common.service.RedisOutboxService;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.enums.OrganTypeEnum;
import com.github.computer114514.transport.domain.dto.ArriveFreightPlanMsgDTO;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.transport.domain.dto.FreightPushMsgDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.transport.domain.enums.WaybillExceptionEnum;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import com.github.computer114514.transport.service.entity.WaybillEntity;
import com.github.computer114514.transport.service.mapper.WayBillMapper;
import com.github.computer114514.transport.service.outbox.MongoOutboxService;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.service.service.RouteService;
import com.github.computer114514.transport.service.service.WayBillService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.github.computer114514.common.constant.RabbitMqConstant.CACHE_REMOVE_FANOUT;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_CREATE_ROUTE_KEY;
import static com.github.computer114514.common.constant.RabbitMqConstant.COURIER_TASK_DIRECT;
import static com.github.computer114514.transport.domain.enums.WaybillExceptionEnum.PARAMS_ERROR;

@Service
@Transactional(transactionManager = "dataSourceTransactionManager", rollbackFor = Exception.class)
@Slf4j
@RequiredArgsConstructor
public class WayBillServiceImpl extends ServiceImpl<WayBillMapper, WaybillEntity> implements WayBillService {
    private final OrganFeign organFeign;
    private final OrderFeign orderFeign;
    private final RedisTemplate<String,Object> redisTemplate;
    private final RouteService routeService;
    private final OutboxService outboxService;
    private final RedisOutboxService redisOutboxService;
    private final MongoOutboxService mongoOutboxService;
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
        //路线持久化到 Mongo 与运单在同一个本地事务里写入 mongo outbox，由 transport-service 的中继异步写入
        mongoOutboxService.save(orderId + ":route", OutboxConstant.MONGO_ACTION_ROUTE_SAVE, routeDTO);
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
            //不能直接发 MQ，改为在当前事务里写 outbox，由 OutboxRelay 异步可靠投递；
            //bizId 加上 delivery 后缀，避免和下单时写的那条 courierTask.create 消息撞唯一键
            outboxService.save(orderId + ":delivery",
                    COURIER_TASK_DIRECT,
                    COURIER_TASK_CREATE_ROUTE_KEY,
                    dispatchTaskMsgDTO);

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

        //4,运单落库后不直接写 Redis，改为在同一事务里写 outbox，由 OutboxRelay 异步可靠入队
        Integer weight = waybillEntity.getWeight();
        Integer volume = waybillEntity.getVolume();
        FreightDTO freightDTO = new FreightDTO(waybillEntity.getId(), weight, volume, itemInfo);
        String key = FREIGHT_PREFIX + waybillEntity.getCurrentOrganId() + ":" + waybillEntity.getNextOrganId();

        redisOutboxService.save(waybillEntity.getId() + ":createFreight",
                OutboxConstant.REDIS_ACTION_FREIGHT_PUSH,
                new FreightPushMsgDTO(key, freightDTO));

        log.info("重量为:{}.体积为:{}的物品已写入outbox等待放入Redis",weight,volume);

    }

    @Override
    public void arriveFreightPlan(ArriveFreightPlanMsgDTO arriveFreightPlanMsgDTO) {
        try {
            //1,处理校验参数
            Long organId = arriveFreightPlanMsgDTO.getOrganId();
            List<Long> wayBillIdList = arriveFreightPlanMsgDTO.getWayBillIdList();
            if (ObjectUtil.isEmpty(organId) || CollUtil.isEmpty(wayBillIdList)) {
                throw new MyException(WaybillExceptionEnum.PARAMS_ERROR);
            }
            OrganDTO organDTO = organFeign.getById(organId);
            if (ObjectUtil.isEmpty(organDTO)) {
                throw new MyException(WaybillExceptionEnum.ORGAN_NOT_FOUND);
            }

            //更新当前运单的"当前机构"和"下一站机构"
            onArriveList(wayBillIdList, organId);
            //2,对每个运单进行流转：要么给快递员分发任务，要么继续发往下一站

            //根据运单id列表获取运单详细信息列表
            List<WayBillDTO> wayBillDTOList = getBatch(wayBillIdList);
            //制作一张hash表，把id和DTO对应起来
            HashMap<Long, WayBillDTO> wayBillIdDTOHashMap = new HashMap<>();
            wayBillDTOList.forEach(wayBillDTO -> {
                wayBillIdDTOHashMap.put(wayBillDTO.getId(), wayBillDTO);
            });
            //根据订单ids获取订单信息
            List<String> orderIds = wayBillDTOList.stream().map(WayBillDTO::getOrderId).distinct().toList();
            List<OrderDTO> orderDTOList = orderFeign.getBatch(orderIds);
            //制作hash表，把orderId和DTO对应起来
            HashMap<String, OrderDTO> orderIdDTOHashMap = new HashMap<>();
            orderDTOList.forEach(orderDTO -> {
                orderIdDTOHashMap.put(orderDTO.getId(), orderDTO);
            });

            for (Long l : wayBillIdList) {
                //2.2获取到运单详细信息(DTO)
                WayBillDTO wayBillDTO = wayBillIdDTOHashMap.get(l);
                //如果没有运单，异常
                if (ObjectUtil.isEmpty(wayBillDTO)) {
                    throw new MyException("运单有错误!");
                }
                //2.3获取到运单对应订单
                OrderDTO orderDTO = orderIdDTOHashMap.get(wayBillDTO.getOrderId());
                //2.4如果是营业部，需要做特别判断，因为只有到达营业部了，才有可能到终点
                if (OrganTypeEnum.getByCode(organDTO.getType()) == OrganTypeEnum.AGENCY) {
                    //需要做一个特殊的判断
                    //2.5.1遍历list
                    if (ObjectUtil.equal(wayBillDTO.getEndOrganId(), organId)) {
                        //如果到达了，那就要给快递员分配任务了(rabbit)。
                        DispatchTaskMsgDTO dispatchTaskMsgDTO = DispatchTaskMsgDTO.builder()
                                .name(orderDTO.getReceiverName())
                                .orderId(orderDTO.getId())
                                .phone(orderDTO.getReceiverPhone())
                                .address(orderDTO.getReceiverAddress())
                                .itemInfo(orderDTO.getItemInfo())
                                .longitude(orderDTO.getReceiverLongitude())
                                .latitude(orderDTO.getReceiverLatitude())
                                .taskType(CourierTaskTypeEnum.DISPATCH)
                                .estimateWeight(orderDTO.getWeight())
                                .estimateVolume(orderDTO.getVolume())
                                .build();
                        rabbitTemplate.convertAndSend(COURIER_TASK_DIRECT, COURIER_TASK_CREATE_ROUTE_KEY, dispatchTaskMsgDTO);
                        //到达终点了，就不用再进入了
                        continue;
                    }
                    //没到终点就继续
                }
                //2.3不是的话也不用判断了，直接构建freightDTO
                FreightDTO freightDTO = new FreightDTO();
                freightDTO.setWaybillId(wayBillDTO.getId());
                freightDTO.setItemInfo(orderDTO.getItemInfo());
                freightDTO.setWeight(orderDTO.getWeight());
                freightDTO.setVolume(orderDTO.getVolume());

                //2.4构建key塞入redis
                String key = FREIGHT_PREFIX + organId + ":" + wayBillDTO.getNextOrganId();

                //先入keys的set
                redisTemplate.opsForSet().add(FREIGHT_A2B_KEYS, key);
                //再把货物存进对应的list
                redisTemplate.opsForList()
                        .leftPush(key, freightDTO);

                //2.5删除对应运单对应订单的用户端轨迹缓存
                CacheRemoveMsgDTO cacheRemoveMsgDTO = new CacheRemoveMsgDTO();
                cacheRemoveMsgDTO.setCacheNames("track_cache");
                cacheRemoveMsgDTO.setKey(orderDTO.getId());
                rabbitTemplate.convertAndSend(CACHE_REMOVE_FANOUT, "", cacheRemoveMsgDTO);
            }
        } catch (RuntimeException e) {
            throw new MyException("流轉物件邏輯出錯!" + e.getMessage());
        }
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
    public List<String> setWaybillStatusListLocal(List<Long> list, WaybillStatusEnum waybillStatusEnum) {
        //只更新本地 waybill 状态并返回订单id列表；订单状态更新由 WayBillFlowService 编排
        //因为MP的In，如果list传null会直接对全表更新非常危险，而传空列表会拼贴出in()报错，太逊了这个In
        if(CollUtil.isEmpty(list)){
            return List.of();
        }

        //把list中运单状态更新
        lambdaUpdate()
                .set(WaybillEntity::getStatus,waybillStatusEnum)
                .in(WaybillEntity::getId,list)
                .update();
        List<WaybillEntity> waybillEntities = listByIds(list);
        return waybillEntities.stream().map(WaybillEntity::getOrderId).toList();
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
