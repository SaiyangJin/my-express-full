package com.github.computer114514.config;

import com.github.computer114514.interceptors.CourierInterceptor;
import com.github.computer114514.interceptors.TokenInterceptor;
import com.github.computer114514.interceptors.UserTokenInterceptor;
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
