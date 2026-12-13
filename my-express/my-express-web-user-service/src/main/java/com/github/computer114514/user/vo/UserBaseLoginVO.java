package com.github.computer114514.user.vo;

import com.github.computer114514.common.vo.BaseLoginVO;
import lombok.Data;
import lombok.EqualsAndHashCode;

/**
 * 登录vo
 */
@EqualsAndHashCode(callSuper = true)
@Data
public class UserBaseLoginVO extends BaseLoginVO<UserBaseInfoVO> {
    //可以再扩展一下用户登录的特定属性
}
