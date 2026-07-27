package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.transport.domain.dto.AmapGeoCodeResult;
import com.github.computer114514.transport.service.service.MapService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;
@Service
public class AMapServiceImpl implements MapService {
    @Value("${amap.api-key}")
    private String apiKey;
    @Value("${amap.geo-code-url}")
    private String geoCodeUrl;

    @Override
    public AmapGeoCodeResult geoCode(String address) {
        //构建请求参数类，一共要构建key、address两个参数
        Map<String, Object> params = new HashMap<>();
        params.put("key",apiKey);
        params.put("address",address);
        //向高德url发送请求
        HttpResponse res = HttpRequest.get(geoCodeUrl).form(params).timeout(4000).execute();
        //处理请求逻辑，结果belike:https://lbs.amap.com/api/webservice/guide/api/georegeo#t6
        System.out.println(res);
        //1,处理请求是否正确
        if(!res.isOk()){
            throw new MyException("请求发生了错误:请检查");
        }
        //2,hutool的request类获取到body字符串
        JSONObject body = JSONUtil.parseObj(res.body());
        String status = body.getStr("status");
        //3，处理高德请求错误返回
        if(StrUtil.equals(status,"0")){
            throw new MyException(StrUtil.format("AMap地理编码请求失败:错误码:{},错误信息:{}",body.get("infocode"),body.get("info")));
        }
        //4，获取到geo数组
        JSONArray geocodes = body.getJSONArray("geocodes");
        JSONObject temp = geocodes.getJSONObject(0);
        return JSONUtil.toBean(temp, AmapGeoCodeResult.class);

    }
}
