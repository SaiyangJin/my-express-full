package com.github.computer114514.vo;

import lombok.Data;

/**
 * 登录vo
 */
@Data
public class UserLoginVO {
    /**
     * 登录必须的token
     */
    private String token;

    private  UserInfoVO userInfoVO;
}
