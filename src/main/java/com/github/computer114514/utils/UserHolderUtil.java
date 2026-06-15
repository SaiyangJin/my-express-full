package com.github.computer114514.utils;

import com.github.computer114514.dto.UserInfoDTO;
import org.springframework.stereotype.Component;

@Component
public class UserHolderUtil {
    /**
     * 保存到线程中
     */
    public void save(UserInfoDTO userInfoDTO){
        ThreadLocal<UserInfoDTO> userInfoDTOThreadLocal = new ThreadLocal<>();
        //保存
        userInfoDTOThreadLocal.set(userInfoDTO);
    }
    /**
     * 取出线程中的user对象
     */
    public UserInfoDTO get(){
        return new ThreadLocal<UserInfoDTO>().get();
    }

}
