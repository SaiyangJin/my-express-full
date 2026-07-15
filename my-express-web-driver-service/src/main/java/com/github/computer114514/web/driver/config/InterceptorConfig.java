package com.github.computer114514.web.driver.config;

import com.github.computer114514.web.driver.interceptor.DriverInterceptor;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Service
@RequiredArgsConstructor
public class InterceptorConfig implements WebMvcConfigurer {
    private final DriverInterceptor driverInterceptor;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(driverInterceptor).addPathPatterns("/driver/**");
    }
}
