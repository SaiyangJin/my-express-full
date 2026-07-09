package com.github.computer114514.common.utils;

import com.github.computer114514.common.dto.BaseInfoDTO;
import org.springframework.stereotype.Component;

@Component
public class HolderUtil {
    private static final ThreadLocal<BaseInfoDTO> threadLocal = new ThreadLocal<>();

    public void save(BaseInfoDTO infoDTO){
        threadLocal.set(infoDTO);
    }
    public BaseInfoDTO get(){
        return threadLocal.get();
    }
}
