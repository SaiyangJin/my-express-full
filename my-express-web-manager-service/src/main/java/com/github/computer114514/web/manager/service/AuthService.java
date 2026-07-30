package com.github.computer114514.web.manager.service;

import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.vo.BaseInfoVO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.web.manager.vo.AdminLoginRequestVO;

public interface AuthService {
    ResponseEntity<BaseLoginVO<BaseInfoVO>> login(AdminLoginRequestVO adminLoginRequestVO);
}
