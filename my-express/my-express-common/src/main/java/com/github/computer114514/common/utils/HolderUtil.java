package com.github.computer114514.common.utils;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.enums.BaseException;
import com.github.computer114514.common.exception.MyWebException;
import org.springframework.stereotype.Component;

/**
 * 用户鉴权用的 ThreadLocal 工具类
 * @param <T>
 */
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
    public long getId(){
        return threadLocal.get().getId();
    }
    //清除threadLocal 数据的方法，防止线程池场景下的内存泄漏和脏数据问题
    public void remove(){
        threadLocal.remove();
    }
}
