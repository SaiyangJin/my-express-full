package com.github.computer114514.vo;

import com.baomidou.mybatisplus.annotation.TableId;
import lombok.Data;

/**
 * 用户vo
 */
@Data
public class UserInfoVO {

    private Long id;

    private String account;

    private  String userName;

    private String phoneNumber;
}
