package com.github.computer114514.user.api.feign;

import com.github.computer114514.user.domain.dto.UserBaseInfoDTO;
import com.github.computer114514.user.domain.dto.UserLoginDTO;
import com.github.computer114514.user.domain.dto.UserLoginResponseDTO;

public interface UserFeign  {
    UserLoginResponseDTO login(UserLoginDTO userLoginDTO);

    UserBaseInfoDTO getByUserId(Long userId);
}
