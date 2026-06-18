package com.github.computer114514.common.vo;

import lombok.Data;

@Data
public class BaseLoginVO<T>{
    /**
     * 登录必须的token
     */
    private String token;

    private T infoVO;
}
