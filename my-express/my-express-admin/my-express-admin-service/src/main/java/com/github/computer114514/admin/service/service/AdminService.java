package com.github.computer114514.admin.service.service;

import com.github.computer114514.admin.domain.dto.AdminLoginRequestDTO;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.vo.BaseLoginVO;
import jakarta.validation.Valid;

public interface AdminService {
    BaseLoginVO<BaseInfoDTO> login(@Valid AdminLoginRequestDTO adminLoginRequestDTO);
}
