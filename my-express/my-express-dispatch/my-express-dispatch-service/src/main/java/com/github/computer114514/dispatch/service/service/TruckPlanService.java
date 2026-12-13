package com.github.computer114514.dispatch.service.service;

import com.github.computer114514.driver.api.feign.DriverFeign;
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.bytebuddy.implementation.bytecode.Throw;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * 因为要使用R4j的熔断功能，而Feign接口不好写兜底方法，且Aop拦截FeignBean方法不稳定
 * 所以写了一个包装类来方便R4j注解的使用
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TruckPlanService {
    private final DriverFeign driverFeign;

    //启动r4j熔断的注解，启用driverFeign对应的配置，再传入一个兜底的方法,保证服务可用性
    @CircuitBreaker(name="driverFeign",fallbackMethod = "getRelaxestDriverFallback")
    public Long getRelaxestDriver( Long startOrganId){
        log.info("⭐⭐⭐请求了getRelaxestDriver接口⭐⭐⭐");
        return driverFeign.getRelaxestDriver(startOrganId);
    }


    //获取最轻松的司机的补偿方法
    private Long getRelaxestDriverFallback(Long startOrganId, Throwable e){
        log.warn("DriverFeign的getRelaxestDriver接口已被熔断，返回默认空值null，异常信息如下",e);
        return null;
    }

}
