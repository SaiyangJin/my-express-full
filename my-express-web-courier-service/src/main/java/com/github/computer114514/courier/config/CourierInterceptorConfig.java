package com.github.computer114514.courier.config;

import com.github.computer114514.courier.interceptor.CourierInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@RequiredArgsConstructor
@Configuration
public class CourierInterceptorConfig implements WebMvcConfigurer {
    private final  CourierInterceptor courierInterceptor;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        //不要怕courier/login,还有白名单兜底
        registry.addInterceptor(courierInterceptor).addPathPatterns("/courier/**");
    }
}
