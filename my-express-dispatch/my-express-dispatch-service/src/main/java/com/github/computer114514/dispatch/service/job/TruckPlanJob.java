package com.github.computer114514.dispatch.service.job;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.base.api.feign.TruckFeign;
import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.dispatch.api.feign.DispatchFeign;
import com.github.computer114514.dispatch.api.feign.TaskWayBillFeign;
import com.github.computer114514.dispatch.domain.dto.TaskWaybillDTO;
import com.github.computer114514.dispatch.service.entity.TaskWaybillEntity;
import com.github.computer114514.driver.api.feign.TransportTaskFeign;
import com.github.computer114514.driver.domain.dto.DriverDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.api.feign.DriverFeign;
import com.github.computer114514.driver.domain.enums.TransportTaskStatusEnum;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.xxl.job.core.handler.annotation.XxlJob;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
@Component
@Slf4j
public class TruckPlanJob {
    @Resource
    private RedisTemplate<String,Object> redisTemplate;
    @Resource
    private TruckFeign truckFeign;
    @Resource
    private DriverFeign driverFeign;
    @Resource
    private TransportTaskFeign transportTaskFeign;
    @Resource
    private TaskWayBillFeign taskWayBillFeign;
    @Resource
    private DispatchFeign dispatchFeign;
    @XxlJob("truck_plan")
    public void truckPlan(){
        //0,先分配一辆卡车
        Set<String> keys = redisTemplate.keys("freight:**");

        //这边的话，需要获取redis的所有key，找到以freight开头的，找到中间的机构Id，然后找找这个机构空闲的卡车
        for (String key : keys) {
            //0 寻找空闲的卡车
            String[] split = key.split(":");
            String startOrganIdStr = split[1];
            String endOrganId = split[2];
            Long startOrganId = Convert.toLong(startOrganIdStr);
            TruckDTO unDispatchedTruck = truckFeign.getUnDispatchedTruck(startOrganId);
            if(ObjectUtil.isEmpty(unDispatchedTruck)){
                //TODO 人工分配卡车;
            }
            Integer maxVolume = unDispatchedTruck.getVolume();
            Integer maxWeight = unDispatchedTruck.getWeight();
            //1,消费redis队列：加入对应task--waybill数据还有所谓的重量体积,先保存到一个list里后面获取到taskId之后一次性保存。
            //每个key对应一条路线，while反复取出，直到取不出来了/车被填满了；每取一个weight和volume++，，然后还要加入队列，方便保存。
            Integer weight=0;
            Integer volume=0;
            ArrayList<FreightDTO> freightDTOS = new ArrayList<>();
            while(true){
                FreightDTO freightDTO=null;
                try{
                    freightDTO = (FreightDTO) redisTemplate.opsForList().rightPop(key);
                    if (ObjectUtil.isEmpty(freightDTO)
                            || (freightDTO).getWeight()+weight>maxWeight
                            || (freightDTO).getVolume()+volume>maxVolume)
                    {
                        if(ObjectUtil.isNotEmpty(freightDTO)){
                            redisTemplate.opsForList().rightPush(key,freightDTO);
                        }
                        break;
                    }
                    //条件都满足才能继续取
                    weight+=freightDTO.getWeight();
                    volume+=freightDTO.getVolume();
                    freightDTOS.add(freightDTO);
                }catch (Exception e){
                    log.error("处理redis货物信息错误：{}",e.getMessage());
                    if (freightDTO != null) {
                        redisTemplate.opsForList().rightPush(key,freightDTO);
                    }
                }
            }
            //2,给司机分配任务：TransportTaskDTO构建
            //2.1找到当前机构最空闲的司机
            DriverDTO relaxestDriver = dispatchFeign.getRelaxestDriver(startOrganId);
            //封装任务DTo
            TransportTaskDTO transportTaskDTO = TransportTaskDTO.builder()
                    .driverId(relaxestDriver.getId())
                    .startId(startOrganId)
                    .endId(Convert.toLong(endOrganId))
                    .truckId(unDispatchedTruck.getId())
                    .weight(weight)
                    .volume(volume)
                    .status(TransportTaskStatusEnum.CREATED)
                    .build();
            Long taskId = transportTaskFeign.dispatchTransportTask(transportTaskDTO);
            //3,保存到运单-任务表
            List<TaskWaybillDTO> list = freightDTOS.stream().map(freightDTO -> {
                TaskWaybillDTO taskWaybillDTO = new TaskWaybillDTO();
                taskWaybillDTO.setTaskId(taskId);
                taskWaybillDTO.setWaybillId(freightDTO.getWaybillId());
                taskWaybillDTO.setCreateTime(LocalDateTime.now());
                taskWaybillDTO.setLoadTime(LocalDateTime.now());
                return taskWaybillDTO;
            }).toList();
            taskWayBillFeign.saveBatch(list);
        }
    }
}
