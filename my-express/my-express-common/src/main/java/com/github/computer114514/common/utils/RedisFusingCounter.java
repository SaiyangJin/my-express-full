package com.github.computer114514.common.utils;

import com.github.computer114514.common.enums.RedisFusingCounterStatusEnum;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

/**
 * redis熔断计数器类，
 */
@Slf4j
@Component
@Getter
public class RedisFusingCounter {
    //记录失败次数
    private final AtomicInteger count=new AtomicInteger(0);
    //记录当前状态
    private volatile RedisFusingCounterStatusEnum redisFusingCounterStatus=RedisFusingCounterStatusEnum.CLOSE;
    //记录到期时间(volatile异变的)
    private volatile long timeUntil=0L;
    //阈值，到达阈值后会触发熔断
    private final static int countlevel=5;
    //原子引用类，就是说同时只有一个线程能成功
    private final AtomicReference<Thread> atomicReference=new AtomicReference<>();
    //尝试获取锁
    public boolean tryAcquire(){
        atomicReference.set(null);

        //如果当前状态是CLOSE，熔断关闭，直接true
        if (redisFusingCounterStatus.equals(RedisFusingCounterStatusEnum.CLOSE)){
            return true;
        }
        //如果当前是Half-open，但是其他线程已经在更新了，返回false
        if (redisFusingCounterStatus.equals(RedisFusingCounterStatusEnum.HALF_OPEN)){
            return false;
        }
        //如果当前处于熔断，就判断过没有无到期，如果到期了，且"抢到了锁"，那就true，不然就false
        if (redisFusingCounterStatus.equals(RedisFusingCounterStatusEnum.OPEN)){
            //获取一个探针名额，限制只有一个请求能成为探针
            log.info("尝试获取探针名额,当前atomicReference：{},当前时间：{},过期时间：{},当前剩余时间：{}",atomicReference.get(),System.currentTimeMillis(),timeUntil,timeUntil-System.currentTimeMillis());
            if (System.currentTimeMillis()>timeUntil&&atomicReference.compareAndSet(null,Thread.currentThread())){
                log.info("当前状态：{}，获取到探针名额",redisFusingCounterStatus);
                redisFusingCounterStatus = RedisFusingCounterStatusEnum.HALF_OPEN;
//                请求只有获取到探针名额或者当前非熔断，才能获得
                return true;
            }
        }
        //没到期，false
        return false;
    }
    /**
     * 如果请求成功了
     */
    public void recordSuccess(){
        //快照，防止别的线程误删
        RedisFusingCounterStatusEnum s = redisFusingCounterStatus;

        //如果当前状态是OPEN，熔断，成功无意义，忽略
        if (s.equals(RedisFusingCounterStatusEnum.OPEN)){
            return;
        }
        //当前是CLOSE，成功也就成功了，清个0,这里atomic不是探针身份，不需要置空atomicReference
        if (s.equals(RedisFusingCounterStatusEnum.CLOSE)){
            count.set(0);
            return;
        }
        //如果是Half，那成功了，就可以转成CLOSE，同时把count也清0，重头来，把atomic也置null，可以下一个进行了
        if (s.equals(RedisFusingCounterStatusEnum.HALF_OPEN)&&atomicReference.get()==Thread.currentThread()){
            redisFusingCounterStatus = RedisFusingCounterStatusEnum.CLOSE;
            count.set(0);
            atomicReference.set(null);
            log.info("探针成功，当前状态：{}",redisFusingCounterStatus);
        }
    }
    /**
     * 如果请求失败了
     */
    public void recordFailure(){
        //保证原子性的快照
        RedisFusingCounterStatusEnum s = redisFusingCounterStatus;

        //如果当前是CLOSE
        if (s.equals(RedisFusingCounterStatusEnum.CLOSE)){
            //失败次数加以

            //如果失败次数达到了阈值
            if (count.incrementAndGet()>=countlevel){
                //则把状态改为OPEN
                redisFusingCounterStatus = RedisFusingCounterStatusEnum.OPEN;
                //把到期时间改为现在时间+30秒
                timeUntil = System.currentTimeMillis()+30000;
                count.set(0);
            }

        }
        //如果当前是HALF_OPEN
        if (s.equals(RedisFusingCounterStatusEnum.HALF_OPEN)){
            //那就说明失败了，如果自己是探针，改成OPEN，时间重置
            if (atomicReference.get()==Thread.currentThread()){
                redisFusingCounterStatus = RedisFusingCounterStatusEnum.OPEN;
                timeUntil = System.currentTimeMillis()+30000;
                //同时清除探针名额
                atomicReference.set(null);
            }
            log.info("探针失败，当前状态：{}，过期时间-现在时间：{}",redisFusingCounterStatus, timeUntil-System.currentTimeMillis());
            //如果自己不是探针的失败，忽略
        }
        //如果当前是OPEN,熔断了，根本不应该出现这种情况，忽略
    }
    //


}
