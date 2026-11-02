package com.github.computer114514.dispatch.service.mq;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.constant.RabbitMqConstant;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.rabbit.CacheRemoveMsgDTO;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;

import com.github.computer114514.dispatch.domain.dto.ArriveFreightPlanMsgDTO;
import com.github.computer114514.dispatch.domain.enums.DispatchExceptionEnum;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.organ.domain.enums.OrganTypeEnum;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.List;

@Slf4j
@Component
public class ArriveFreightPlanListener {
    @Resource
    private OrganFeign organFeign;
    @Resource
    private TransportFeign transportFeign;
    @Resource
    private RabbitTemplate rabbitTemplate;
    @Resource
    private OrderFeign orderFeign;
    @Resource
    private RedisTemplate<String,Object> redisTemplate;
    private static final String FREIGHT_A2B_KEYS = "freight_A2B_keys";
    private static final String  FREIGHT_PREFIX="freight:";

    /**
     * 货物到站流转方法，传入到达的机构id和到站的运单号列表
     * @param arriveFreightPlanMsgDTO
     */
    @RabbitListener(queues = RabbitMqConstant.DISPATCH_ARRIVE_FREIGHT_PLAN_QUEUE)
    public void arriveFreightPlan(ArriveFreightPlanMsgDTO arriveFreightPlanMsgDTO){
        try{
            //1,处理校验参数
            Long organId = arriveFreightPlanMsgDTO.getOrganId();
            List<Long> wayBillIdList = arriveFreightPlanMsgDTO.getWayBillIdList();
            if(ObjectUtil.isEmpty(organId)|| CollUtil.isEmpty(wayBillIdList)){
                throw new MyException(DispatchExceptionEnum.PARAMS_ERROR);
            }
            OrganDTO organDTO = organFeign.getById(organId);
            if(ObjectUtil.isEmpty(organDTO)){
                throw new MyException(DispatchExceptionEnum.ORGAN_NOT_FOUND);
            }
            //更新当前运单的"当前机构"和"下一站机构"
            transportFeign.waybillOnArriveList(wayBillIdList,organId);
            //2,对每个运单进行流转：要么给快递员分发任务，要么继续发往下一站

            //根据运单id列表获取运单详细信息列表
            List<WayBillDTO> wayBillDTOList = transportFeign.getBatch(wayBillIdList);
            //制作一张hash表，把id和DTO对应起来
            HashMap<Long, WayBillDTO> wayBillIdDTOHashMap = new HashMap<>();
            wayBillDTOList.forEach(wayBillDTO -> {
                wayBillIdDTOHashMap.put(wayBillDTO.getId(),wayBillDTO);
            });
            //根据订单ids获取订单信息
            List<String> orderIds = wayBillDTOList.stream().map(WayBillDTO::getOrderId).distinct().toList();
            List<OrderDTO> orderDTOList = orderFeign.getBatch(orderIds);
            //制作hash表，把orderId和DTO对应起来
            HashMap<String, OrderDTO> orderIdDTOHashMap = new HashMap<>();
            orderDTOList.forEach(orderDTO -> {
                orderIdDTOHashMap.put(orderDTO.getId(),orderDTO);
            });

            for (Long l : wayBillIdList) {
                //2.2获取到运单详细信息(DTO)
                WayBillDTO wayBillDTO = wayBillIdDTOHashMap.get(l);
                //如果没有运单，异常
                if(ObjectUtil.isEmpty(wayBillDTO)){
                    throw new MyException("运单有错误!");
                }
                //2.3获取到运单对应订单
                OrderDTO orderDTO = orderIdDTOHashMap.get(wayBillDTO.getOrderId());
                //2.4如果是营业部，需要做特别判断，因为只有到达营业部了，才有可能到终点
                if(OrganTypeEnum.getByCode(organDTO.getType())==OrganTypeEnum.AGENCY){
                    //需要做一个特殊的判断
                    //2.5.1遍历list
                    if(ObjectUtil.equal(wayBillDTO.getEndOrganId(),organId)){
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
                        rabbitTemplate.convertAndSend(RabbitMqConstant.COURIER_TASK_EXCHANGE,RabbitMqConstant.COURIER_TASK_CREATE_ROUTE_KEY,dispatchTaskMsgDTO);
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
                redisTemplate.opsForSet().add(FREIGHT_A2B_KEYS,key);
                //再把货物存进对应的list
                redisTemplate.opsForList()
                        .leftPush(key,freightDTO);

                //2.5删除对应运单对应订单的用户端轨迹缓存
                CacheRemoveMsgDTO cacheRemoveMsgDTO = new CacheRemoveMsgDTO();
                cacheRemoveMsgDTO.setCacheNames("track_cache");
                cacheRemoveMsgDTO.setKey(orderDTO.getId());
                rabbitTemplate.convertAndSend(RabbitMqConstant.CACHE_REMOVE_FANOUT,"",cacheRemoveMsgDTO);
//                @Cacheable(cacheNames = "track_cache",key = "#orderId")
            }
        }catch(RuntimeException e){
            throw new MyException("流轉物件邏輯出錯!"+e.getMessage());
        }
    }

}

