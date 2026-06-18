package com.github.computer114514.common.dto;

import lombok.Data;

@Data
public class BaseLoginDTO {
    /**
     * 账号
     */
    private  String account;
    /**
     * 密码
     */
    private String password;
}
