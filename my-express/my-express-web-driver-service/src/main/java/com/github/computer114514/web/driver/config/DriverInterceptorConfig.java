package com.github.computer114514.web.driver.config;

import com.github.computer114514.web.driver.interceptor.DriverInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
@Service
@RequiredArgsConstructor
@Configuration
public class DriverInterceptorConfig implements WebMvcConfigurer {
    private final DriverInterceptor driverInterceptor;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(driverInterceptor).addPathPatterns("/driver/**");
    }
}
