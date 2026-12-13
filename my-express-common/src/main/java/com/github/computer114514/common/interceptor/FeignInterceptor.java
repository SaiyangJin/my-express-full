package com.github.computer114514.common.interceptor;

import cn.hutool.core.codec.Base64;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.convert.Convert;
import cn.hutool.core.util.ByteUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.json.JSONUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.utils.HolderUtil;
import jakarta.annotation.Resource;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;

//core-service服务层的拦截器，不同于校验用于保存信息
@Component
public class FeignInterceptor implements HandlerInterceptor {
    @Resource
    private HolderUtil<BaseInfoDTO> holderUtil;
    @Override
    //handler 参数可以获取到你当前执行的controller的方法，也就是被调用的处理器对象
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {

        String baseInfoBase64 = request.getHeader("base-info");
        byte[] decode = Base64.decode(baseInfoBase64);
        if(ObjectUtil.isEmpty(decode)||decode.length==0){
            return true;
        }
        String baseInfo = new String(decode, StandardCharsets.UTF_8);
        if(ObjectUtil.isEmpty(baseInfo)){
            return true;
        }
        BaseInfoDTO baseInfoDTO = JSONUtil.toBean(baseInfo, BaseInfoDTO.class);
//        if(ObjectUtil.isEmpty(baseInfoDTO)){
//            return true;
//        }
        holderUtil.save(baseInfoDTO);
        return true;
    }
}
