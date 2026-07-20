package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.baomidou.mybatisplus.core.metadata.OrderFieldInfo;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.courier.api.feign.CourierTaskFeign;
import com.github.computer114514.courier.domain.dto.task.DispatchTaskMsgDTO;
import com.github.computer114514.courier.domain.enums.CourierTaskTypeEnum;
import com.github.computer114514.oms.api.feign.OrderFeign;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.transport.domain.dto.WayBillDTO;
import com.github.computer114514.transport.domain.enums.WaybillStatusEnum;
import com.github.computer114514.transport.service.entity.WaybillEntity;
import com.github.computer114514.transport.service.mapper.WayBillMapper;
import com.github.computer114514.transport.domain.dto.RouteDTO;
import com.github.computer114514.transport.service.service.WayBillService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.geo.Point;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
@Slf4j
public class WayBillServiceImpl extends ServiceImpl<WayBillMapper, WaybillEntity> implements WayBillService {
    @Resource
    private OrganFeign organFeign;
    @Resource
    private OrderFeign orderFeign;
    @Resource
    private CourierTaskFeign courierTaskFeign;
    @Resource
    private RedisTemplate<String,Object> redisTemplate;

    private static final String  FREIGHT_PREFIX="freight:";

    @Override
    public void generateWaybillByRoute(RouteDTO routeDTO) {
        String orderId = routeDTO.getOrderId();
        //防止两次创建运单。幂等性校验
        WaybillEntity one = lambdaQuery().eq(WaybillEntity::getOrderId, orderId).eq(WaybillEntity::getStatus, WaybillStatusEnum.CREATED).one();
        if(ObjectUtil.isNotEmpty(one)){
            throw new RuntimeException("运单已经创建!");
        }

        Long endBid = routeDTO.getEndId();
        Long startBid = routeDTO.getStartId();
        List<Point> pointList = routeDTO.getPointList();
        OrderDTO orderDTO = orderFeign.getByOrderId(orderId);
        if(ObjectUtil.isEmpty(orderDTO)){
            throw new RuntimeException("订单找不到!");
        }
        //1,判断起点终点是否一致
        String itemInfo = orderDTO.getItemInfo();
        if(ObjectUtil.equal(startBid,endBid)){
            //TODO 2,如果一致，就直接给运递员分发派件任务(rabbit)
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
            courierTaskFeign.sendDispatchTaskMsg(dispatchTaskMsgDTO);
            return ;
        }
        // （任务dto:name,orderId,phone,address,itemInfo,longitude,latitude,taskType）
        //3,如果不一致，那就依照点列表生成一份运单。
        OrganDTO nextorganDTO=organFeign.getByCoordinate(pointList.get(1).getX(),pointList.get(1).getY());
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
        redisTemplate.opsForList()
                .leftPush(FREIGHT_PREFIX+waybillEntity.getCurrentOrganId()+":"+waybillEntity.getNextOrganId()+":",freightDTO);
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


}
