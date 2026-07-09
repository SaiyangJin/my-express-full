package com.github.computer114514.common.config;

import com.github.computer114514.common.interceptor.CourierInterceptor;
import com.github.computer114514.common.interceptor.UserTokenInterceptor;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Configuration
public class InterceptorConfig implements WebMvcConfigurer {
    @Resource
    private UserTokenInterceptor userTokenInterceptor;
    @Resource
    private CourierInterceptor courierInterceptor;


    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(courierInterceptor).addPathPatterns("/courier/**");
        registry.addInterceptor(userTokenInterceptor).addPathPatterns("/user/**");
        WebMvcConfigurer.super.addInterceptors(registry);
    }
}
