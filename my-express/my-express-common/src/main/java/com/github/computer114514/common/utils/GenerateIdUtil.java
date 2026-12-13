package com.github.computer114514.common.utils;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.properties.TinyIdProperties;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

/**
 *  运用滴滴开源的tinyId生产分布式唯一id 的 工具类
 */
@Component
@EnableConfigurationProperties(TinyIdProperties.class)
public class GenerateIdUtil {
//    @Value("${tinyId.baseUrl}")
//    private String baseUrl;

    @Resource
    private TinyIdProperties tinyIdProperties;

    private final String myLog="MY";
    private final String  TRANSPORT_TASK_PREFIX="DTT";

    private final Integer timeOut=3000;

    private final String OrderBizType="user_order";
    private final String OrderToken="0f673adf80504e2eaa552f5d791b644c";


    private final String TransportTaskBizType="transport_task";
    private final String TransportTaskToken="0f673adf80504e2eaa552f5d791b644b";

    /**
     * 专门生产用户订单id的工具类
     * @return
     */
    public String generateOrderId(){

        Map<String, Object> params = new HashMap<>();
        params.put("bizType",OrderBizType);
        params.put("token",OrderToken);
        HttpResponse response;
        try {
            response = HttpRequest.get(tinyIdProperties.getBaseUrl()).form(params).timeout(timeOut).execute();
        } catch (Exception e) {
            throw new MyException("tinyId生成Id错误!"+e.getMessage());
        }
        if(!response.isOk()){
            return "";
        }
        String id = response.body();
        return myLog+id;
    }

    /**
     * 生产运输任务id的工具类
     * @return
     */
    public String generateTransportTaskId(){

        Map<String, Object> params = new HashMap<>();
        params.put("bizType",TransportTaskBizType);
        params.put("token",TransportTaskToken);
        HttpResponse response;
        try {
            response = HttpRequest.post(tinyIdProperties.getBaseUrl()).form(params).timeout(timeOut).execute();
        } catch (Exception e) {
            throw new MyException("tinyId生成Id错误!"+e.getMessage());
        }
        if(!response.isOk()){
            return "";
        }
        String id = response.body();
        return TRANSPORT_TASK_PREFIX+id;
    }
}
