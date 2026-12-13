package com.github.computer114514.web.manager.config;

import com.github.computer114514.web.manager.interceptor.ManagerTokenInterceptor;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Service
@RequiredArgsConstructor
@Configuration
public class ManagerInterceptorConfig implements WebMvcConfigurer {
    private final ManagerTokenInterceptor managerTokenInterceptor;
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(managerTokenInterceptor).addPathPatterns("/manager/**");
    }
}
