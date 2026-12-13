package com.github.computer114514.common.filter;

import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.utils.HolderUtil;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.junit.jupiter.api.Order;
import org.springframework.core.Ordered;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

//这个web请求的自定义拦截器类，我用它在请求结束的时候做一些逻辑
@Component
@RequiredArgsConstructor
@Order(Ordered.HIGHEST_PRECEDENCE)
public class ThreadLocalCleanupFilter extends OncePerRequestFilter {
    private final HolderUtil<BaseInfoDTO> holderUtil;
    @Override
    protected void doFilterInternal(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        //先执行对应的逻辑
        try {
            filterChain.doFilter(request,response);
        } finally {
            //无论是否报错，都要remove
            holderUtil.remove();
        }
    }
}
