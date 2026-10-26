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
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 应对缓存击穿设置的类，逻辑更新，还要自定义缓存
 */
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
    private final String cacheKeyPrefix ="organStats:";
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
        if(ObjectUtil.isNotEmpty(rBloomFilter)&&!rBloomFilter.contains(organId)){
            return new StatsDTO();
        }
        String cacheKey = cacheKeyPrefix + organId.toString();
        //先检查Caffeine缓存，如果没有再走下面的缓存,如果没有就是null
        Object cacheValue = cache.getIfPresent(cacheKey);
        //判断缓存有无，有就直接返回,这个instanceOf如果是null或者不是StataDTO，直接返回
        if(cacheValue instanceof StatsDTO){
            return (StatsDTO) cacheValue;
        }
        //走到这里说明没走Caffeine缓存，等会需要回写

        //如果没有这个对象，或者这个对象过期了，就调用异步更新方法
        /*
          - redis里面没有这个key||这个key的value是空的，那就返回更新方法
          - 如果不为空，那就判断过没过期，如果过期异步调用更新方法
          - 不管过没过期，返回缓存值
         */
        OrganStatsRedisDTO organStatsRedisDTO = null;
        try {
            organStatsRedisDTO = (OrganStatsRedisDTO) redisTemplate.opsForValue().get(cacheKey);
        } catch (Exception e) {
            //如果redis有异常，那就只能硬着头皮去查数据库了，顺便更新caffeine
            log.error("Redis 获取缓存数据失败",e);
            asyncUpdateOrganStatCache(organId, cacheKey);
            return new StatsDTO();
        }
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

    private void asyncUpdateOrganStatCache(Long organId, String cacheKey) {
        try {
            executorService.submit(()->{
                //异步就是交给别的线程去执行，然后逻辑是抢锁并且执行更新缓存，保证了即使有无数个请求建立了无数线程，也只有一个线程在更新缓存。
                RLock lock = redissonClient.getLock("lock:" + cacheKey);
                boolean isHasLock = lock.tryLock();
                if(isHasLock){
                    try {
                        //检查缓存有没有更新了，如果更新了，那就不用更新了
                        OrganStatsRedisDTO organStatsRedisDTO ;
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
                        updateOrganStatsCache(organId);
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
     * 查询机构状态并且更新 Redis 缓存的方法
     * @param organId
     * @return
     */
    private StatsDTO updateOrganStatsCache(Long organId) {
        String cacheKey = cacheKeyPrefix + organId.toString();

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

        try {
            redisTemplate.opsForValue().set(cacheKeyPrefix +organId.toString(),organStatsRedisDTO);
        } catch (Exception e) {
            //如果redis有异常，那么本异步更新方法就异常了
            log.error("Redis 获取缓存数据失败",e);
        }
        //3,顺便保存到Caffeine
        cache.put(cacheKey,organStatsRedisDTO.getStatsDTO());
        return statsDTO;
    }

    /**
     * 初始化布隆过滤器，类级，这个bean创建的时候，执行一次这个方法，获取一次redis中的布隆过滤器
     */
    @PostConstruct
    public void getRBloomFilter(){
        try {
            //跑redis去获取布隆过滤器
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
