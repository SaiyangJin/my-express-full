package com.github.computer114514.dto;

import lombok.Data;
import org.springframework.stereotype.Component;

/**
 *
 * 用户数据传递dto
 */
@Data
public class UserInfoDTO {
    /**
     * 用户id(最重要)
     */
    private Long id;
        /**
         * 账号
         */
    private String account;
        /**
         * 用户名
         */
    private  String userName;
    /**
     * 手机号
     */
    private String phoneNumber;
}
