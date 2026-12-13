package com.github.computer114514.common.dto;

import lombok.Data;

@Data
public class BaseInfoDTO {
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
    private  String name;
    /**
     * 手机号
     */
    private String phone;

    private String image;
}
