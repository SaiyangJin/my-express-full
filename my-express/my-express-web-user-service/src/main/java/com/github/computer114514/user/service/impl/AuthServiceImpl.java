package com.github.computer114514.user.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.user.api.feign.UserFeign;
import com.github.computer114514.user.domain.dto.UserLoginDTO;
import com.github.computer114514.user.domain.dto.UserLoginResponseDTO;
import com.github.computer114514.user.service.AuthService;
import com.github.computer114514.user.vo.UserBaseInfoVO;
import com.github.computer114514.user.vo.UserBaseLoginVO;
import com.github.computer114514.user.vo.UserLoginRequestVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
@Service
public class AuthServiceImpl implements AuthService {
    @Resource
    private UserFeign userFeign;

    @Override
    public UserBaseLoginVO login(UserLoginRequestVO userLoginRequestVO) {
        UserLoginDTO userDTO = BeanUtil.copyProperties(userLoginRequestVO, UserLoginDTO.class);
        UserLoginResponseDTO userLoginResponseDTO = userFeign.login(userDTO);
        UserBaseLoginVO userLoginVO = new UserBaseLoginVO();
        userLoginVO.setToken(userLoginResponseDTO.getToken());
        userLoginVO.setInfoVO(BeanUtil.copyProperties(userLoginResponseDTO.getInfoVO(), UserBaseInfoVO.class));
        return userLoginVO;
    }
}
