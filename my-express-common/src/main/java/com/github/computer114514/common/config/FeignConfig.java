package com.github.computer114514.common.config;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.map.MapUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSON;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.HolderUtil;
import feign.*;
import feign.codec.Decoder;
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
//    @Bean
//    public ResponseInterceptor responseInterceptor(){
//        return new ResponseInterceptor() {
//            @Override
//            public Object intercept(InvocationContext invocationContext, Chain chain) throws Exception {
//                //feign返回的可能是普通对象和数据类型，也可能是responseentity(如果经过了全局异常处理器)
//                Response response = invocationContext.response();
//                //获取请求体
//                Response.Body body = response.body();
//                if(ObjectUtil.isEmpty(body)){
//                    //如果没有返回值，就继续
//                    return chain.next(invocationContext);
//                }
//                String jsonStr = JSONUtil.toJsonStr(Util.toString(body.asReader(StandardCharsets.UTF_8)));
//                if (!JSONUtil.isTypeJSON(JSONUtil.toJsonStr(jsonStr))) {
//                    //返回如null、123、"123"
//                    return chain.next(invocationContext);
//                }
//                JSONObject bodyJson = JSONUtil.parseObj(jsonStr);
//                //检查对象有无code和msg，确认是不是entity
//                String code = bodyJson.getStr("code");
//                if(ObjectUtil.isEmpty(code)){
//                    return chain.next(invocationContext);
//                }
//                String msg = bodyJson.getStr("msg");
//                if(ObjectUtil.isEmpty(msg)){
//                    return chain.next(invocationContext);
//                }
//                //大概率就是entity了
//                throw new MyWebException(Convert.toInt(code),msg);
//            }
//        };
//    }


    @Bean
    public Decoder feignDecoder(ObjectProvider<HttpMessageConverters> messageConverters) {
        // 1. 拿到 Spring Boot 3 默认的“翻译官” (Spring 会自动帮你处理泛型和日期)
        Decoder defaultDecoder = new ResponseEntityDecoder(new SpringDecoder(messageConverters::getIfAvailable));

        // 2. 返回我们的“拦截器”
        return (Response response, Type type) -> {
            if (response.body() == null) return defaultDecoder.decode(response, type);

            // 3. 读流 -> 校验 code,msg
            String bodyStr = Util.toString(response.body().asReader(StandardCharsets.UTF_8));

            if (ObjectUtil.isNotEmpty(bodyStr) && JSONUtil.isTypeJSON(bodyStr)) {
                if(JSONUtil.isTypeJSONArray(bodyStr)){
                    return defaultDecoder.decode(response.toBuilder().body(bodyStr, StandardCharsets.UTF_8).build(), type);
                }
                JSONObject json = JSONUtil.parseObj(bodyStr);
                String code = json.getStr("code");
                String msg = json.getStr("msg");

                if (ObjectUtil.isNotEmpty(code) && "500".equals(code)
                        &&ObjectUtil.isNotEmpty(msg)) {
                    // 500 系统级别异常，打印下游服务提示信息
                    //TODO 需要打出下游的微服务名称，代办
                    log.error("【严重】下游微服务出现系统异常！异常信息:{}",msg);
                    // 4.1 特别判断是500,抛出系统级异常,这个MyException就是一个runtime替身罢了。
                    throw new MyException();
                } else if (ObjectUtil.isNotEmpty(code)&&ObjectUtil.isNotEmpty(msg)) {
                    // 4.2 不是 200，不是500，那就是业务异常，返回业务异常类，给前端提示业务错误
                    throw new MyWebException(Integer.parseInt(code),msg);
                }
            }

            // 5. 是 200，把流塞回去，交给 Spring 默认的 Decoder 变成 Java 对象
            return defaultDecoder.decode(response.toBuilder().body(bodyStr, StandardCharsets.UTF_8).build(), type);
        };
    }
}
