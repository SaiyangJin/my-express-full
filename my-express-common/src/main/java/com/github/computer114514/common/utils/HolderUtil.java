package com.github.computer114514.common.utils;

import com.github.computer114514.common.dto.BaseInfoDTO;
import org.springframework.stereotype.Component;

@Component
public class HolderUtil <T extends BaseInfoDTO>{
    private final ThreadLocal<T> threadLocal = new ThreadLocal<>();

    public void save(T infoDTO){
        threadLocal.set(infoDTO);
    }
    public T get(){
        return threadLocal.get();
    }
}
