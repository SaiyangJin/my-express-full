package com.github.computer114514.base.service.service.impl;

import cn.hutool.core.util.ObjectUtil;
import com.github.benmanes.caffeine.cache.Cache;
import com.github.computer114514.base.domain.dto.OrganStatsRedisDTO;
import com.github.computer114514.base.domain.dto.StatsDTO;
import com.github.computer114514.base.service.mapper.StatsMapper;
import com.github.computer114514.base.service.service.StatsService;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.BaseNodeDTO;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.redisson.api.RBloomFilter;
import org.redisson.api.RLock;
import org.redisson.api.RedissonClient;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class StatsServiceImpl implements StatsService {
    @Resource
    private Cache<String, Object> cache;
    private final StatsMapper statsMapper;
    private final ExecutorService executorService = Executors.newFixedThreadPool(2);
    @Resource
    private RedissonClient redissonClient;
    @Resource
    private RedisTemplate<String, Object> redisTemplate;
    private final String redisKeyPrefix="organStats:";
    @Resource
    private OrganFeign organFeign;


    private RBloomFilter<Long> rBloomFilter;
    @Override
    public StatsDTO getStats() {
        return statsMapper.getStats();
    }

    /**
     * 按机构统计，一个 organId 走 6 条独立 SQL
     */
    @Override
    //要实现逻辑过期，就不能使用自定义注解了
//    @Cacheable(cacheNames = "organStats", key = "#organId")
    public StatsDTO getOrganStats(Long organId) {
        if(!rBloomFilter.contains(organId)){
            return new StatsDTO();
        }
        //走到这里说明没走缓存，且业务数据没有传入的organId，有穿透风险,返回空对象

        String redisKey = redisKeyPrefix + organId.toString();

        //如果没有这个对象，或者这个对象过期了，就调用异步更新方法
        /*
          - redis里面没有这个key||这个key的value是空的，那就返回更新方法
          - 如果不为空，那就判断过没过期，如果过期异步调用更新方法
          - 不管过没过期，返回缓存值
         */
        OrganStatsRedisDTO organStatsRedisDTO = (OrganStatsRedisDTO) redisTemplate.opsForValue().get(redisKey);
        if(ObjectUtil.isNull(organStatsRedisDTO)){
            //如果过期了，调用异步更新方法
            try {
                executorService.submit(()->{
                    //异步就是交给别的线程去执行，然后逻辑是抢锁并且执行更新缓存，保证了即使有无数个请求建立了无数线程，也只有一个线程在更新缓存。
                    RLock lock = redissonClient.getLock("lock" + redisKey);
                    boolean isHasLock = lock.tryLock();
                    if(isHasLock){
                        //检查缓存有没有更新了，如果更新了，那就不用更新了
                        if(!ObjectUtil.isNull(redisTemplate.opsForValue().get(redisKey))) {
                            log.debug("缓存有更新，不用更新");
                            return;
                        }
                        try {
                            updateOrganStatsRedisCache(organId);
                        } finally {
                            if(lock.isHeldByCurrentThread()){
                                lock.unlock();
                            }
                        }
                    }
                });
            } catch (Exception e) {
                log.error("刷新统计失败",e);
            }
            return new StatsDTO();
        }else{
            Long expireTime = organStatsRedisDTO.getExpireTime();
            if(System.currentTimeMillis()>expireTime){
                //如果过期了，调用异步更新方法
                asyncUpdateOrganStatCache(organId, redisKey);
            }
        }
        return organStatsRedisDTO.getStatsDTO();
    }

    private void asyncUpdateOrganStatCache(Long organId, String redisKey) {
        try {
            executorService.submit(()->{
                //异步就是交给别的线程去执行，然后逻辑是抢锁并且执行更新缓存，保证了即使有无数个请求建立了无数线程，也只有一个线程在更新缓存。
                RLock lock = redissonClient.getLock("lock" + redisKey);
                boolean isHasLock = lock.tryLock();
                if(isHasLock){
                    try {
                        updateOrganStatsRedisCache(organId);
                    } finally {
                        if(lock.isHeldByCurrentThread()){
                            lock.unlock();
                        }
                    }
                }
            });
        } catch (Exception e) {
            log.error("刷新统计失败",e);
        }
    }

    /**
     * 查询机构状态并且更新redis缓存的方法
     * @param organId
     * @return
     */
    private StatsDTO updateOrganStatsRedisCache(Long organId) {
        //1,查询机构状态
        StatsDTO statsDTO = new StatsDTO();
        statsDTO.setTransportTaskCount(statsMapper.countTransportTasks(organId));
        statsDTO.setCourierTaskCount(statsMapper.countCourierTasks(organId));
        statsDTO.setWaybillCount(statsMapper.countWaybills(organId));
        statsDTO.setDriverCount(statsMapper.countDrivers(organId));
        statsDTO.setCourierCount(statsMapper.countCouriers(organId));
        statsDTO.setTruckCount(statsMapper.countTrucks(organId));
        //2,保存到redis缓存里边去，一个是数据一个是过期时间
        OrganStatsRedisDTO organStatsRedisDTO = new OrganStatsRedisDTO(statsDTO, System.currentTimeMillis() + 60000);
        redisTemplate.opsForValue().set(redisKeyPrefix+organId.toString(),organStatsRedisDTO,30, TimeUnit.SECONDS);
        
        log.debug("数据查询并更新redis缓存成功！更新数据{}",organStatsRedisDTO);
        
        return statsDTO;
    }

    /**
     * 初始化布隆过滤器，类级，这个bean创建的时候，执行一次这个方法，获取一次redis中的布隆过滤器
     */
    @PostConstruct
    public void getRBloomFilter(){
        //跑redis去获取布隆过滤器
        rBloomFilter = redissonClient.getBloomFilter("StatsService");
        //获取到本bean的业务数据，即所有机构的id
        List<Long> list = organFeign.getAllOrgan().stream().map(BaseNodeDTO::getBid).toList();
        //初始化布隆过滤器
        rBloomFilter.tryInit(list.size(),0.01);
        //把每个机构id加入布隆过滤器，这样就初始化完毕了
        list.forEach(rBloomFilter::add);
    }
}
