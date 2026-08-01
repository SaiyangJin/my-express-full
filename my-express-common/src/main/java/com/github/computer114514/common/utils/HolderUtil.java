package com.github.computer114514.common.utils;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.enums.BaseException;
import com.github.computer114514.common.exception.MyWebException;
import org.springframework.stereotype.Component;

@Component
public class HolderUtil <T extends BaseInfoDTO>{
    private final ThreadLocal<T> threadLocal = new ThreadLocal<>();

    public void save(T infoDTO){
        threadLocal.set(infoDTO);
    }
    public T get(){
        T t = threadLocal.get();
        return t;
    }
}
