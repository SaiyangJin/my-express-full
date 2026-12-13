package com.github.computer114514.common.config;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.HolderUtil;
import feign.*;
import feign.codec.Decoder;
import feign.codec.ErrorDecoder;
import io.netty.util.internal.StringUtil;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.boot.autoconfigure.http.HttpMessageConverters;
import org.springframework.cloud.openfeign.support.ResponseEntityDecoder;
import org.springframework.cloud.openfeign.support.SpringDecoder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.naming.spi.ObjectFactory;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.util.Collections;

@Configuration
@Slf4j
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

    /**
     * 拦截statuscode为200的feign调用，因为是200，所以不会是系统级别异常(5xx)，所以没必要知道下游的客户端名
     * 有可能是正常的响应，有可能是错误的json数据。
     * @param messageConverters
     * @return
     */
    @Bean
    public Decoder feignDecoder(ObjectProvider<HttpMessageConverters> messageConverters) {
        // 1. 拿到 Spring Boot 3 默认的“翻译官” (Spring 会自动帮你处理泛型和日期)

        //SpringDecoder 负责基础解码，ResponseEntityDecoder 负责额外处理 ResponseEntity
        Decoder defaultDecoder = new ResponseEntityDecoder(new SpringDecoder(messageConverters::getIfAvailable));

        // 2. 返回我们的“拦截器”
        return (Response response, Type type) -> {
            // 如果响应体为空，直接返回原始数据
            if (response.body() == null) return defaultDecoder.decode(response, type);
            // 3. 读流 -> 校验 code,msg
            String bodyStr = Util.toString(response.body().asReader(StandardCharsets.UTF_8));
            // 当返回的是 json 格式字符串时，进行处理，如果不是，说明没有异常，直接返回即可
            if (ObjectUtil.isNotEmpty(bodyStr) && JSONUtil.isTypeJSON(bodyStr)) {
                //如果是[]json数组的话，无需处理，直接返回
                if(JSONUtil.isTypeJSONArray(bodyStr)){
                    return defaultDecoder.decode(response.toBuilder().body(bodyStr, StandardCharsets.UTF_8).build(), type);
                }
                //解析json，获取json信息
                JSONObject json = JSONUtil.parseObj(bodyStr);
                String code = json.getStr("code");
                String msg = json.getStr("msg");
                //只有当有code，有msg的时候，认为这是一个错误类，才可以抛给全局异常处理器
                if(StrUtil.isNotBlank(code)&&StrUtil.isNotBlank(msg)){
                    throw new MyWebException(Integer.parseInt(code),msg);
                }
            }
            // 5. 是 200，把流塞回去，交给 Spring 默认的 Decoder 变成 Java 对象
            return defaultDecoder.decode(response.toBuilder().body(bodyStr, StandardCharsets.UTF_8).build(), type);
        };
    }

    /**
     * 任何非200，都会进入这个decoder,如果是500+，那就返回系统错误MyException，
     * 否则返回业务错误MyWebException
     * @return
     */
    @Bean
    public ErrorDecoder errorDecoder(){
        return (String methodKey,Response response)-> {
            if (response.body() == null) throw new MyException(StrUtil.format("下游微服务【{}】出现异常,且响应体为空,注意排查",methodKey));
            //MethodKey是Feign客户端的唯一标识
            int status = response.status();
            //如果status大于500，说明是系统错误
            //如果status小于500.说明不是系统级别的错误，是找不到，未授权什么的，这种返回200
            //先把响应体取出来
            String bodyStr="";
            try {
                bodyStr = Util.toString(response.body().asReader(StandardCharsets.UTF_8));
            } catch (IOException e) {
                log.error("读取下游响应失败, method={}", methodKey, e);
            }
            JSONObject json = JSONUtil.parseObj(bodyStr);
            String code = json.getStr("code");
            String msg = json.getStr("msg");
            if(status>=500) {
                return new MyException(StrUtil.format("下游微服务【{}】出现系统异常,异常状态码：{},异常信息：{}", methodKey, code, msg));
            }
            return new MyWebException(status,StrUtil.format("下游微服务【{}】出现业务异常,异常状态码：{},异常信息：{}", methodKey, code, msg));
        };
    }
}
