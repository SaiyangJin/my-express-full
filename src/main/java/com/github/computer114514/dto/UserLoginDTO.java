package com.github.computer114514.dto;


import lombok.Data;


/**
 * 用户登录dto
 */
@Data
public class UserLoginDTO {
    /**
     * 账号
     */
    private  String account;
    /**
     * 密码
     */
    private String password;
}
