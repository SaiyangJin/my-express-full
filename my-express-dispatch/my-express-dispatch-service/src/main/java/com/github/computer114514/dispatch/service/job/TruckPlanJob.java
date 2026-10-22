package com.github.computer114514.dispatch.service.job;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.collection.ListUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.computer114514.base.api.feign.BaseFeign;
import com.github.computer114514.base.domain.dto.TruckDTO;
import com.github.computer114514.base.domain.enums.TruckStatusEnum;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.driver.domain.dto.DriverDTO;
import com.github.computer114514.driver.domain.dto.TransportTaskDTO;
import com.github.computer114514.driver.api.feign.DriverFeign;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.driver.domain.enums.TransportTaskStatusEnum;
import com.github.computer114514.transport.api.TransportFeign;
import com.github.computer114514.transport.domain.dto.FreightDTO;
import com.github.computer114514.transport.domain.dto.TaskWaybillDTO;
import com.xxl.job.core.biz.model.ReturnT;
import com.xxl.job.core.handler.annotation.XxlJob;
import io.seata.spring.annotation.GlobalTransactional;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Component
@Slf4j
public class TruckPlanJob {
    //你引入redis-sion的时候，依赖本身就已经帮你配置好了这个bean，你只需要引入就可以使用这个类操作redis
    @Resource
    private RedisTemplate<String,Object> redisTemplate;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private BaseFeign baseFeign;
    @Resource
    private TransportFeign transportFeign;
    @Resource
    private DriverFeign driverFeign;
    private static final String FREIGHT_A2B_KEYS = "freight_A2B_keys";

    //判断并删除的lua脚本
    private final static String DELETE_LUA= """
            if redis.call('get',KEYS[1]) ==ARGV[1] then
                return redis.call('del',KEYS[1])
            else
                return 0
            end
            """;
    public static final DefaultRedisScript<Long> LUA_DELETE_SCRIPT = new DefaultRedisScript<>(DELETE_LUA, Long.class);

    //定点发车任务，
    @XxlJob("truck_plan")
//    @GlobalTransactional(name="truck_plan")
    public ReturnT<String> truckPlan(String param){
        log.info("开始处理卡车计划任务");
        //0，从set找到keys
        long startNanoTime = System.nanoTime();
        //不要忘记freight:*
        Set<String> keys = stringRedisTemplate.opsForSet().members(FREIGHT_A2B_KEYS);
//        Set<String> keys = redisTemplate.keys("freight:*");
        //计算代码耗时
        log.info("获取到的keys是{}",keys);
//        log.info("获取A地到B地的货物信息的keys耗时：{}nano", (System.nanoTime() - startNanoTime) / 1000000);
        //如果是空的，那就log空一下，然后返回即可
        if(CollUtil.isEmpty(keys)){
            log.info("没有两地之间的货物信息,没有待分配的货物");
            return new ReturnT<>(ReturnT.SUCCESS_CODE,"没有两地之间的货物信息,没有待分配的货物");
        }
        //这边的话，需要获取redis的所有key，找到以freight开头的，找到中间的机构Id，然后找找这个机构空闲的卡车
        for (String key : keys) {

            //取锁，取锁成功才能执行，不然continue
            String lockKey="lock:"+key;
            //生成密钥，防止误操作其他线程的锁
            String lockValue= UUID.randomUUID().toString();
            //加锁
            Boolean isGetLock = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, Duration.of(180, ChronoUnit.SECONDS));
            //只有isGetLock内容正确的等于了True，才能继续逻辑,取锁失败可能是false或者null，null是pipeline和事务的情况下可能会发生的
            if(!Boolean.TRUE.equals(isGetLock)){
                log.warn("本路线正在被处理，跳过");
                continue;
            }
            //成功获取到了锁！开始执行逻辑

            try {
                //出错的货物列表
                LinkedList<FreightDTO> errorFreightDTOList = new LinkedList<>();
                //先判空，如果key对应的货物列表为空，跳过
                //如果没有这个key，或者key对应的货物列表为空

                if(!redisTemplate.hasKey(key)||CollUtil.isEmpty(redisTemplate.opsForList().range(key,0,-1))){
                    log.info("key为空或者key对应的货物列表为空,跳过");
                    continue;
                }
                //0 寻找空闲的卡车
                String[] split = key.split(":");
                String startOrganIdStr = split[1];
                String endOrganIdStr = split[2];
                Long startOrganId = Convert.toLong(startOrganIdStr);
                TruckDTO unDispatchedTruck = baseFeign.getUnDispatchedTruck(startOrganId);
                if(ObjectUtil.isEmpty(unDispatchedTruck)){
                    log.info("没有空闲的卡车，跳过");
                    //TODO 人工分配卡车;
                    continue;
                    //目前就是没车就不发了，很正常
                }
                log.info("寻找空闲的卡车，找到空闲卡车Id：{}",unDispatchedTruck.getId());
                Long driverId = driverFeign.getRelaxestDriver(startOrganId);
                if(driverId==null){
                    log.warn("机构id[{}]当前没有空闲的司机",startOrganIdStr);
                    baseFeign.setTruckStatus(unDispatchedTruck.getId(), TruckStatusEnum.RELAX);
                    //这条路线没有对应的司机，跳过这条路线
                    continue;
                }
                log.debug("找到最空闲的司机Id：{}",driverId);

                Integer maxVolume = unDispatchedTruck.getVolume();
                Integer maxWeight = unDispatchedTruck.getWeight();
                //1,消费redis队列：加入对应task--waybill数据还有所谓的重量体积,先保存到一个list里后面获取到taskId之后一次性保存。
                //每个key对应一条路线，while反复取出，直到取不出来了/车被填满了；每取一个weight和volume++，，然后还要加入队列，方便保存。
                Integer weight=0;
                Integer volume=0;
                //一条路线的货物列表
                ArrayList<FreightDTO> freightDTOS = new ArrayList<>();
                //从redis取出货物，直到redis的list为空
                while(true){
                    //每一次取出的货物
                    FreightDTO freightDTO=null;
                    //为什么要在这边try？因为这边从redis取出，修改数据了，一旦出错，必须维护好数据，做好补偿
                    try{
                        //取出货物
                        freightDTO = (FreightDTO) redisTemplate.opsForList().rightPop(key);
                        //如果list以及空了，或单次卡车重量/体积上限，结束这条路线的装车
                        if (ObjectUtil.isEmpty(freightDTO)
                                || (freightDTO).getWeight()+weight>maxWeight
                                || (freightDTO).getVolume()+volume>maxVolume)
                        {
                            //如果已经取出来了，塞回去，已经装不下了
                            if(ObjectUtil.isNotEmpty(freightDTO)){
                                redisTemplate.opsForList().rightPush(key,freightDTO);
                            }
                            break;
                        }
                        //卡车装上货物，更新重量体积
                        weight+=freightDTO.getWeight();
                        volume+=freightDTO.getVolume();
                        //这样抛出没有错误信息，只有错误位置堆栈
    //                    throw new MyException("处理从机构id[" + startOrganIdStr + "]到机构id[" + endOrganIdStr + "]的列表时调度货物出现错误,错误信息:");
                        //该车货物列表加入本次货物
                        freightDTOS.add(freightDTO);

                    }catch (Exception e){
                        //本次key装箱的时候出现了错误，就需要把货物维护到errorFreightDTOList。
                        log.error("处理从机构id[{}]到机构id[{}]的运单id为[{}]的货物出现错误,错误信息:"
                                ,startOrganIdStr
                                ,endOrganIdStr
                                ,freightDTO==null?"运单id为空,获取当前货物时出现错误!":freightDTO.getWaybillId().toString()
                                ,e);
                        //只有当freightDTO不为空，就是取出来了，才塞到错误货物列表
                        if (freightDTO != null) {
                            errorFreightDTOList.add(freightDTO);
                        }
                    }
                }
                log.info("货物取出成功,信息：总计{}件货物",freightDTOS.size());
                //把解析错误的货物重新放回redis,这部分不能解析，但是还是放在里面备用,注意要擦除泛型
                if(CollUtil.isNotEmpty(errorFreightDTOList)){
                    log.info("有{}件货物解析错误，重新放回redis",errorFreightDTOList.size());
                    redisTemplate.opsForList().rightPushAll(key,errorFreightDTOList.toArray());
                }
                //2,给司机分配任务：TransportTaskDTO构建
                //2.1找到当前机构最空闲的司机
                Long taskId=null;
                try {
    //                List<DriverDTO> relaxDriverList = driverFeign.getRelaxDriverList(startOrganId);
    //                DriverDTO driverDTO = relaxDriverList.get(0);
                    //封装任务DTo
                    TransportTaskDTO transportTaskDTO = TransportTaskDTO.builder()
                            .driverId(driverId)
                            .startId(startOrganId)
                            .endId(Convert.toLong(endOrganIdStr))
                            .truckId(unDispatchedTruck.getId())
                            .weight(weight)
                            .volume(volume)
                            .status(TransportTaskStatusEnum.CREATED)
                            .build();
                    //更改数据的都放到最下面

                    taskId = driverFeign.dispatchTransportTask(transportTaskDTO);
                    log.info("分配给司机:{}成功，任务Id：{}",driverId,taskId);
                    //3,保存到运单-任务表
                    Long finalTaskId = taskId;
                    List<TaskWaybillDTO> list = freightDTOS.stream().map(freightDTO -> {
                        TaskWaybillDTO taskWaybillDTO = new TaskWaybillDTO();
                        taskWaybillDTO.setTaskId(finalTaskId);
                        taskWaybillDTO.setWaybillId(freightDTO.getWaybillId());
                        taskWaybillDTO.setCreateTime(LocalDateTime.now());
                        taskWaybillDTO.setLoadTime(LocalDateTime.now());
                        return taskWaybillDTO;
                    }).toList();
    //                driverFeign.setDriverStatus(driverDTO.getId(), DriverStatusEnum.PREPARING);
                    //3.1分块发送请求

                    List<TaskWaybillDTO> chunk=new LinkedList<>();
                    for(TaskWaybillDTO taskWaybillDTO : list){
                        //3.2达到200，就发送请求
                        if(chunk.size()==200){
                            //3.3发送请求
                            transportFeign.saveTaskWaybillBatch(chunk);
                            //3.4清空list的api
                            chunk.clear();
                        }
                        chunk.add(taskWaybillDTO);
                    }
                    if(!chunk.isEmpty())
                        transportFeign.saveTaskWaybillBatch(chunk);
                    log.info("保存运单-任务表成功，任务Id：{}",taskId);
                } catch (Exception e) {
                    //一旦后续逻辑出错，立马补偿，把freightDTOS，就是取出来的，重新放回redis
                    log.error("处理从机构id[{}]到机构id[{}]的列表时出现错误,错误信息:"
                            ,startOrganIdStr
                            ,endOrganIdStr
                            ,e);
                    if(CollUtil.isNotEmpty(freightDTOS)){
                        redisTemplate.opsForList().rightPushAll(key,freightDTOS.toArray());
                    }
                    //补偿其他逻辑

                    //司机状态补回来
                    driverFeign.setDriverStatus(driverId, DriverStatusEnum.RELAX);
                    //卡车状态也要补回来
                    baseFeign.setTruckStatus(unDispatchedTruck.getId(), TruckStatusEnum.RELAX);
                    //司机任务去除
                    if(taskId!=null){
                        driverFeign.removeTask(taskId);
                        //任务-运单删除
                        transportFeign.removeTaskWaybillByTaskId(taskId);
                    }

                    throw new MyException("处理从机构id[" + startOrganIdStr + "]到机构id[" + endOrganIdStr + "]的列表时调度司机出现错误,错误信息:" , e);
                }
                log.info("装车逻辑正确结束");
                //演示超时情况，锁会不会释放
            } catch (MyException e) {
                //这里逻辑冗余，为了演示，不写也没事，异常会直接上抛。
                throw e;
            }finally {
                //成不成功都会删除锁
                try {
                    stringRedisTemplate.execute(LUA_DELETE_SCRIPT
                            ,List.of(lockKey)
                            ,lockValue);
                } catch (Exception e) {
                    //防止执行lua抛异常吞掉原始异常
                    log.error("执行删除锁[{}]脚本时出现错误,错误信息:",lockKey,e);
                }
            }
        }
        return new ReturnT<>(ReturnT.SUCCESS_CODE,"处理成功");
    }
}
