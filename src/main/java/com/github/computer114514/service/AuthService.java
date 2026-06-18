package com.github.computer114514.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.domian.entity.UserEntity;
import com.github.computer114514.dto.UserLoginDTO;
import com.github.computer114514.vo.UserBaseLoginVO;

public interface AuthService extends IService<UserEntity>  {
    ResponseEntity<UserBaseLoginVO> login(UserLoginDTO userLoginDTO);
}
