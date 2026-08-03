package com.github.computer114514.transport.service.service.impl;

import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.StrUtil;
import cn.hutool.http.HttpRequest;
import cn.hutool.http.HttpResponse;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;

import com.github.computer114514.common.dto.CoordinateDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.transport.domain.dto.AmapGeoCodeResult;
import com.github.computer114514.transport.service.service.MapService;
import org.checkerframework.checker.nullness.qual.NonNull;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
@Service
public class AMapServiceImpl implements MapService {
    @Value("${amap.api-key}")
    private String apiKey;
    @Value("${amap.geo-code-url}")
    private String geoCodeUrl;
    @Value("${amap.driver-route-plan}")
    private String driverRoutePlanUrl;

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
            throw new MyException("地图Api请求发生了错误:请检查");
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

    @Override
    public List<CoordinateDTO> driverRoutePlan(List<CoordinateDTO> list) {
        //获取首尾点
        CoordinateDTO start = list.get(0);
        CoordinateDTO end = list.get(list.size() - 1);
        String startOrganCoordinate = getCoordinateStr(start);
        String endOrganCoordinate = getCoordinateStr(end);
        //处理为字符串
        StringBuilder stringBuilder = new StringBuilder();
        list.forEach(one->{
            stringBuilder.append(getCoordinateStr(one));
            stringBuilder.append(";");
        });
        stringBuilder.deleteCharAt(stringBuilder.length()-1);

        Map<String, Object> params = new HashMap<>();
        params.put("key",apiKey);
        params.put("origin",startOrganCoordinate);
        params.put("destination",endOrganCoordinate);
        params.put("waypoints",stringBuilder.toString());
        params.put("show_fields","polyline");

        HttpResponse res = HttpRequest.get(driverRoutePlanUrl).form(params).timeout(4000).execute();

        //处理结果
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
        JSONArray steps = body.getJSONObject("route").getJSONArray("paths").getJSONObject(0).getJSONArray("steps");
        //处理一步步
        List<CoordinateDTO> coordinateDTOS = new ArrayList<>();
        for (int i = 0; i < steps.size(); i++) {
            JSONObject step = steps.getJSONObject(i);
            String polyline = step.getStr("polyline");
            polylineToList(polyline,coordinateDTOS);
        }
        return coordinateDTOS;

    }

    private void polylineToList(String polyline, List<CoordinateDTO> coordinateDTOS) {
        String[] split = polyline.split(";");
        for (String str : split) {
            coordinateDTOS.add(createCoordinateByStr(str));
        }
    }

    private CoordinateDTO createCoordinateByStr(String str) {
        String[] split = str.split(",");
        CoordinateDTO coordinateDTO = new CoordinateDTO();
        coordinateDTO.setLongitude(Convert.toDouble(split[0]));
        coordinateDTO.setLatitude(Convert.toDouble(split[1]));
        return coordinateDTO;
    }

    private static @NonNull String getCoordinateStr(CoordinateDTO start) {
        return Convert.toStr(start.getLongitude()) + "," + Convert.toStr(start.getLatitude());
    }
}
