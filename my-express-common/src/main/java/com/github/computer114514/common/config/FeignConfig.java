package com.github.computer114514.common.config;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.utils.HolderUtil;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.annotation.Resource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

@Configuration
public class FeignConfig {
    @Resource
    private HolderUtil<BaseInfoDTO> holderUtil;
    //feign调用请求拦截器。
    @Bean
    public RequestInterceptor requestInterceptor(){
        return new RequestInterceptor() {
            @Override
            public void apply(RequestTemplate requestTemplate) {
                BaseInfoDTO baseInfoDTO = holderUtil.get();
                if(ObjectUtil.isEmpty(baseInfoDTO)){
                    return;
                }
                //feign传入json会出问题，转为base64编码
                String jsonStr = JSONUtil.toJsonStr(baseInfoDTO);
                String decode = Base64.encode(jsonStr.getBytes(StandardCharsets.UTF_8));
                requestTemplate.header("base-info", decode);
            }
        };
    }
}
