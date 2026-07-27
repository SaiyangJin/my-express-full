package com.github.computer114514.user.service.service;

import com.github.computer114514.user.domain.dto.UserBaseInfoDTO;
import com.github.computer114514.user.domain.dto.UserLoginDTO;
import com.github.computer114514.user.domain.dto.UserLoginResponseDTO;

public interface UserService {
    UserLoginResponseDTO login(UserLoginDTO userLoginDTO);

    UserBaseInfoDTO getByUserId(Long userId);
}
