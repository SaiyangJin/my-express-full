package com.github.computer114514.common.config;

import com.github.computer114514.common.interceptor.FeignInterceptor;
import jakarta.annotation.Resource;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnClass;
import org.springframework.context.annotation.Conditional;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.web.servlet.DispatcherServlet;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@ConditionalOnClass(DispatcherServlet.class)
@Configuration
@RequiredArgsConstructor
public class MvcConfig implements WebMvcConfigurer {
    private final FeignInterceptor feignInterceptor;

    private final QueryParamConverterFactory queryParamConverterFactory;

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(feignInterceptor);
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        //注册转化工厂
        registry.addConverterFactory(queryParamConverterFactory);
    }
}
