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
import org.springframework.dao.DuplicateKeyException;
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
    private final RouteService routeService;
    private final OutboxService outboxService;
    private final RedisOutboxService redisOutboxService;
    private final MongoOutboxService mongoOutboxService;
    private final RabbitTemplate rabbitTemplate;

    private static final String  FREIGHT_PREFIX="freight:";

    @Override
    public void generateWaybillByRoute(RouteDTO routeDTO) {
        String orderId = routeDTO.getOrderId();
        Long endBid = routeDTO.getEndId();
        Long startBid = routeDTO.getStartId();
        List<CoordinateDTO> pointList = routeDTO.getPointList();


        //1，幂等性校验，防止先后请求重复创建运单
        WaybillEntity one = lambdaQuery().eq(WaybillEntity::getOrderId, orderId).one();
        if(ObjectUtil.isNotEmpty(one)){
            throw new MyException("路线数据对应运单已经创建!");
        }


        //2，校验订单
        OrderDTO orderDTO = orderFeign.getByOrderId(orderId);
        if(ObjectUtil.isEmpty(orderDTO)){
            throw new MyException("路线数据对应订单不存在!");
        }


        //3，路线数据保存到Mongodb
        String itemInfo = orderDTO.getItemInfo();
        if(ObjectUtil.equal(startBid,endBid)){
            //如果起点终点一致，就直接派发快递员任务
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
            //outbox 写入内部已对唯一键冲突做幂等忽略
            outboxService.save(OutboxConstant.BIZ_SAME_ORGAN_DISPATCH_COURIER_TASK + ":" + orderId,
                    COURIER_TASK_DIRECT,
                    COURIER_TASK_CREATE_ROUTE_KEY,
                    dispatchTaskMsgDTO);
            return;
        }


        //4,如果不一致，那就依照点列表生成一份运单。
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
        try {
            save(waybillEntity);
        } catch (DuplicateKeyException e) {
            log.info("订单{}对应运单已经创建!运单id={}忽略本次", orderId,waybillEntity.getId());
            return;
        }
        log.info("起点站为:{},终点站为:{}的运单创建成功",startBid,endBid);


        //5，路线持久化到 Mongo 与运单在同一个本地事务里写入 mongo outbox，由 transport-service 的中继异步写入
        mongoOutboxService.save(OutboxConstant.BIZ_ROUTE_PLAN_SAVE_ROUTE + ":" + orderId,
                OutboxConstant.MONGO_ACTION_ROUTE_SAVE, routeDTO);


        //6，运单落库后把货物信息写入 Redis
        Integer weight = waybillEntity.getWeight();
        Integer volume = waybillEntity.getVolume();
        FreightDTO freightDTO = new FreightDTO(waybillEntity.getId(), weight, volume, itemInfo);
        String key = FREIGHT_PREFIX + waybillEntity.getCurrentOrganId() + ":" + waybillEntity.getNextOrganId();
        redisOutboxService.save(OutboxConstant.BIZ_CREATE_WAYBILL_PUSH_FREIGHT + ":" + waybillEntity.getId(),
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


            //2，CAS幂等 更新运单的"当前机构"和"下一站机构"，只有本次真正更新成功的运单才继续流转
            //（重复消息/并发请求/旧消息会被幂等跳过）
            List<Long> updatedWaybillIds = onArriveList(wayBillIdList, organId);
            if (CollUtil.isEmpty(updatedWaybillIds)) {
                log.info("机构{}本次没有需要流转的运单(可能已处理过)，直接返回", organId);
                return;
            }

            //3，对本次更新成功的运单进行流转：要么给快递员分发任务，要么继续发往下一站
            List<WayBillDTO> wayBillDTOList = getBatch(updatedWaybillIds);

            //3.1 制作一张hash表，把waybillId和waybillDTO对应起来，把orderId和orderDTO对应起来
            HashMap<Long, WayBillDTO> wayBillIdDTOHashMap = new HashMap<>();
            wayBillDTOList.forEach(wayBillDTO -> {
                wayBillIdDTOHashMap.put(wayBillDTO.getId(), wayBillDTO);
            });
            List<String> orderIds = wayBillDTOList.stream().map(WayBillDTO::getOrderId).distinct().toList();
            List<OrderDTO> orderDTOList = orderFeign.getBatch(orderIds);
            HashMap<String, OrderDTO> orderIdDTOHashMap = new HashMap<>();
            orderDTOList.forEach(orderDTO -> {
                orderIdDTOHashMap.put(orderDTO.getId(), orderDTO);
            });

            //3.2 开始流转运单
            for (Long l : updatedWaybillIds) {

                //3.2.1获取到运单详细信息(DTO)
                WayBillDTO wayBillDTO = wayBillIdDTOHashMap.get(l);
                if (ObjectUtil.isEmpty(wayBillDTO)) {
                    throw new MyException("运单有错误!");
                }

                //3.2.2获取到运单对应订单
                OrderDTO orderDTO = orderIdDTOHashMap.get(wayBillDTO.getOrderId());

                //3.2.3 如果是营业部，需要做特别判断，因为只有到达营业部了，才有可能到终点
                if (OrganTypeEnum.getByCode(organDTO.getType()) == OrganTypeEnum.AGENCY) {

                    //到达了终点，直接给快递员分配任务
                    if (ObjectUtil.equal(wayBillDTO.getEndOrganId(), organId)) {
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
                        //到达终点营业部后的派件任务写入 outbox，与运单到站 CAS 更新在同一本地事务里提交
                        outboxService.save(OutboxConstant.BIZ_ARRIVE_DISPATCH_COURIER_TASK + ":" + wayBillDTO.getOrderId() + ":" + organId,
                                COURIER_TASK_DIRECT, COURIER_TASK_CREATE_ROUTE_KEY, dispatchTaskMsgDTO);
                        continue;
                    }
                }

                //3.2.4 不是营业部的话说明没有到终点，继续流转，运单对应货物塞入redis
                FreightDTO freightDTO = new FreightDTO();
                freightDTO.setWaybillId(wayBillDTO.getId());
                freightDTO.setItemInfo(orderDTO.getItemInfo());
                freightDTO.setWeight(orderDTO.getWeight());
                freightDTO.setVolume(orderDTO.getVolume());

                String key = FREIGHT_PREFIX + organId + ":" + wayBillDTO.getNextOrganId();

                //货物推入下一段 Redis 调度队列改为写 redis outbox，和运单到站 CAS 更新同事务提交
                redisOutboxService.save(OutboxConstant.BIZ_ARRIVE_PUSH_FREIGHT + ":" + wayBillDTO.getId() + ":" + organId,
                        OutboxConstant.REDIS_ACTION_FREIGHT_PUSH,
                        new FreightPushMsgDTO(key, freightDTO));

                //3.2.5 删除对应运单对应订单的用户端轨迹缓存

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
    public List<Long> onArriveList(List<Long> waybillIdList, Long organId) {
        List<Long> updatedWaybillIds = new ArrayList<>();
        if (CollUtil.isEmpty(waybillIdList)) {
            return updatedWaybillIds;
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

        for (Long waybillId : distinctIds) {
            WayBillDTO wayBillDTO = waybillMap.get(waybillId);
            if (ObjectUtil.isEmpty(wayBillDTO)) {
                log.warn("运单{}不存在，跳过到站处理", waybillId);
                continue;
            }
            //幂等门控：只有"运输中"且"下一站就是当前到达机构"的运单才处理
            //重复消息/并发请求/运单已流转到后面/旧消息都会在这被跳过
            if (ObjectUtil.notEqual(wayBillDTO.getStatus(), WaybillStatusEnum.IN_TRANSIT)
                    || ObjectUtil.notEqual(wayBillDTO.getNextOrganId(), organId)) {
                log.info("运单{}状态={}、下一站={}，不需要在机构{}处理，跳过",
                        waybillId, wayBillDTO.getStatus(), wayBillDTO.getNextOrganId(), organId);
                continue;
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

            //CAS 更新：状态 + 下一站作为条件，行锁串行化并发请求，只有一个能更新成功
            boolean update = lambdaUpdate()
                    .eq(WaybillEntity::getId, waybillId)
                    .eq(WaybillEntity::getStatus, WaybillStatusEnum.IN_TRANSIT)
                    .eq(WaybillEntity::getNextOrganId, organId)
                    .set(WaybillEntity::getCurrentOrganId, organId)
                    .set(WaybillEntity::getNextOrganId, nextOrganId)
                    .set(WaybillEntity::getStatus, ObjectUtil.equal(organId, nextOrganId)
                            ? WaybillStatusEnum.ARRIVED_END
                            : WaybillStatusEnum.ARRIVED_NODE)
                    .update();
            if (update) {
                updatedWaybillIds.add(waybillId);
            } else {
                log.info("运单{}已被其他请求并发处理，跳过", waybillId);
            }
        }
        return updatedWaybillIds;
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

        if(CollUtil.isEmpty(list)){
            return List.of();
        }

        //制作 necessaryStatus
        WaybillStatusEnum necessaryStatus = switch (waybillStatusEnum) {
            case ARRIVED_END, ARRIVED_NODE -> WaybillStatusEnum.IN_TRANSIT;
            case IN_TRANSIT -> WaybillStatusEnum.ARRIVED_NODE;
            case CREATED -> throw new MyException("不能将运单状态设置为创建！");
        };

        //把list中运单状态更新
        boolean update = lambdaUpdate()
                .set(WaybillEntity::getStatus, waybillStatusEnum)
                .in(WaybillEntity::getId, list)
                .eq(WaybillEntity::getStatus, necessaryStatus)
                .update();

        if (!update) {
            throw new MyException(WaybillExceptionEnum.WAYBILL_STATUS_ERROR);
        }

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
