package com.github.computer114514.base.service.service.impl;

import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.computer114514.base.domain.dto.OrganStatsRedisDTO;
import com.github.computer114514.base.domain.dto.StatsDTO;
import com.github.computer114514.base.service.mapper.StatsMapper;
import com.github.computer114514.base.service.service.StatsService;
import com.github.computer114514.common.annoations.RedisFusing;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.utils.RedisFusingCounter;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.BaseNodeDTO;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import javax.sound.midi.SysexMessage;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 应对缓存击穿设置的类，逻辑更新，还要自定义缓存
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class StatsServiceImpl implements StatsService {
    private final RedisFusingCounter redisFusingCounter;

    @Resource
    private Cache<String, Object> cache;
    private final StatsMapper statsMapper;
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    private final String cacheKeyPrefix ="organStats:";
    @Resource
    private OrganFeign organFeign;

    private final AtomicReference<Thread> atomicReference=new AtomicReference<>();

    private RBloomFilter<Long> rBloomFilter;
    @Override
    public StatsDTO getStats() {
        return statsMapper.getStats();
    }

    /**
     * 按机构统计，一个 organId 走 6 条独立 SQL
     */
    @Override
    @RedisFusing(fallback = "getOrganStatsFallback")
    //要实现逻辑过期，就不能使用自定义注解了
//    @Cacheable(cacheNames = "organStats", key = "#organId")
    public StatsDTO getOrganStats(Long organId) {

        String cacheKey = cacheKeyPrefix + organId.toString();
        //先检查Caffeine缓存，如果没有再走下面的缓存,如果没有就是null
        Object cacheValue = cache.getIfPresent(cacheKey);
        //判断缓存有无，有就直接返回,这个instanceOf如果是null或者不是StataDTO，直接返回
        if(cacheValue instanceof StatsDTO){
            return (StatsDTO) cacheValue;
        }
        if(ObjectUtil.isNotEmpty(rBloomFilter)&&!rBloomFilter.contains(organId)){
            return new StatsDTO();
        }
        //走到这里说明没走Caffeine缓存，等会需要回写
        OrganStatsRedisDTO organStatsRedisDTO = (OrganStatsRedisDTO) redisTemplate.opsForValue().get(cacheKeyPrefix + organId.toString());

        /*
          - redis里面没有这个key||这个key的value是空的，那就返回更新方法
          - 如果不为空，那就判断过没过期，如果过期异步调用更新方法
          - 不管过没过期，返回缓存值
         */
        if(ObjectUtil.isNull(organStatsRedisDTO)){
            //走到这个地方说明Caffeine和Redis同时失效了，也就是缓存击穿了
            //那就异步更新缓存数据
            asyncUpdateOrganStatCache(organId, cacheKey);
            return new StatsDTO();
        }else{
            //有Redis缓存，判断有没有过期
            Long expireTime = organStatsRedisDTO.getExpireTime();
            if(System.currentTimeMillis()>expireTime){
                //如果过期了，调用异步更新缓存方法
                asyncUpdateOrganStatCache(organId, cacheKey);
            }else{
                //没过期，说明redis缓存正常，那就回写Caffeine
                cache.put(cacheKey,organStatsRedisDTO.getStatsDTO());
            }
        }
        return organStatsRedisDTO.getStatsDTO();
    }

    /**
     * redis不行时候的补偿函数，因为aop粒度是整个业务了，所以redis失效，先看caffeine，再查数据库
     */
    public StatsDTO getOrganStatsFallback(Long organId){
        String cacheKey = cacheKeyPrefix + organId.toString();
        Object cacheValue = cache.getIfPresent(cacheKey);
        //判断缓存有无，有就直接返回,这个instanceOf如果是null或者不是StataDTO，直接返回
        if(cacheValue instanceof StatsDTO){
            return (StatsDTO) cacheValue;
        }
        //走到这里说明caffeine无效，既然redis也异常了，要么硬着头皮查数据库，要么返回旧值，查数据库吧，因为做了应对缓存雪崩的机制，应该不会有很大的后果
//        log.warn("Redis异常熔断，去查数据库返回数据");
        //caffeine锁抢一个查库名额,就是有就返回，
        //caffeine保证，只有一个线程能走到lambda，其他的都堵塞等待lambda结果，也是一种经典的CAS
        return (StatsDTO) cache.get(cacheKey, k->
                //如果没有就执行这个逻辑
                getOrganStatsByMysql(organId)
                //不用手动put，caffeine已经帮你put好了
        );
    }

    private void asyncUpdateOrganStatCache(Long organId, String cacheKey) {
        try {
            executorService.submit(()->{
                boolean isHasLock;
                RLock lock=redissonClient.getLock("lock:" + cacheKey);
                //异步就是交给别的线程去执行，然后逻辑是抢锁并且执行更新缓存，保证了即使有无数个请求建立了无数线程，也只有一个线程在更新缓存。
                if(redisFusingCounter.tryAcquire()){
                    try {
                        //尝试获取锁(访问redis)
                        isHasLock = lock.tryLock(0, TimeUnit.SECONDS);
                        redisFusingCounter.recordSuccess();
                    } catch (Exception e) {
                        redisFusingCounter.recordFailure();
                        throw new MyException("Redis获取锁失败！",e);
                    }
                }else{
                    //这里走不了兜底，直接报错吧。
                    throw new MyException(StrUtil.format("Redis服务熔断！请检查Redis服务状态，目前还有{}s开始尝试重连",redisFusingCounter.getTimeUntil()-System.currentTimeMillis()));
                }
                if(isHasLock){
                    try {
                        //检查缓存有没有更新了，如果更新了，那就不用更新了
                        OrganStatsRedisDTO organStatsRedisDTO;
                        try {
                            organStatsRedisDTO = (OrganStatsRedisDTO) redisTemplate.opsForValue().get(cacheKey);
                        } catch (Exception e) {
                            //如果redis有异常，那么本异步更新方法就异常了
                            log.error("Redis 获取缓存数据失败",e);
                            return;
                        }
                        if(!ObjectUtil.isNull(organStatsRedisDTO)) {
                            //检查有无还要检查过期
                            Long expireTime = organStatsRedisDTO.getExpireTime();
                            //如果没有过期，不用更新了
                            if(System.currentTimeMillis()<expireTime){
                                return;
                            }
                        }
                        //缓存数据为空或者已经过期,开始更新
                        StatsDTO organStatsByMysql = getOrganStatsByMysql(organId);
                        OrganStatsRedisDTO newOrganStatsRedisDTO=new OrganStatsRedisDTO();
                        newOrganStatsRedisDTO.setStatsDTO(organStatsByMysql);
                        newOrganStatsRedisDTO.setExpireTime(System.currentTimeMillis()+30000);
                        try {
                            redisTemplate.opsForValue().set(cacheKeyPrefix +organId.toString(),newOrganStatsRedisDTO);
                        } catch (Exception e) {
                            //如果redis有异常，兜底继续
                            log.error("Redis 更新缓存数据失败",e);
                        }
                        //3,顺便保存到Caffeine
                        cache.put(cacheKey,newOrganStatsRedisDTO.getStatsDTO());
                    } finally {
                        if(lock.isHeldByCurrentThread()){
                            lock.unlock();
                        }
                    }
                }
            });
        } catch (Exception e) {
            log.error("更新机构数据缓存失败",e);
        }
    }

    /**
     * mysql查询机构状态的方法
     * @param organId
     * @return
     */
    private StatsDTO getOrganStatsByMysql(Long organId) {
        StatsDTO statsDTO = new StatsDTO();
        statsDTO.setTransportTaskCount(statsMapper.countTransportTasks(organId));
        statsDTO.setCourierTaskCount(statsMapper.countCourierTasks(organId));
        statsDTO.setWaybillCount(statsMapper.countWaybills(organId));
        statsDTO.setDriverCount(statsMapper.countDrivers(organId));
        statsDTO.setCourierCount(statsMapper.countCouriers(organId));
        statsDTO.setTruckCount(statsMapper.countTrucks(organId));
        return statsDTO;
    }

    /**
     * 初始化布隆过滤器，类级，这个bean创建的时候，执行一次这个方法，获取一次redis中的布隆过滤器
     * ps：因为这个方法只在启动的时候调用，所以不加redis熔断了
     */
    @PostConstruct
    public void getRBloomFilter(){
        try {
            //跑redis去获取布隆过滤
            rBloomFilter = redissonClient.getBloomFilter("StatsService");
            //获取到本bean的业务数据，即所有机构的id
            List<Long> list = organFeign.getAllOrgan().stream().map(BaseNodeDTO::getBid).toList();
            //初始化布隆过滤器
            rBloomFilter.tryInit(list.size(),0.01);
            //把每个机构id加入布隆过滤器，这样就初始化完毕了
            list.forEach(rBloomFilter::add);
        } catch (Exception e) {
            //出现了错误，说明布隆过滤器初始化失败，那就赋空值
            rBloomFilter = null;
            log.error("布隆过滤器初始化失败",e);
        }
    }
}
