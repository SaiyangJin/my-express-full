package com.github.computer114514.web.manager.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.admin.api.feign.AdminFeign;
import com.github.computer114514.admin.domain.dto.AdminLoginRequestDTO;
import com.github.computer114514.admin.domain.enums.AdminExceptionEnum;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.vo.BaseInfoVO;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.web.manager.service.AuthService;
import com.github.computer114514.web.manager.vo.AdminLoginRequestVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {
    @Resource
    private AdminFeign adminFeign;


    @Override
    public ResponseEntity<BaseLoginVO<BaseInfoVO>> login(AdminLoginRequestVO adminLoginRequestVO) {
//        String account = adminLoginRequestVO.getAccount();
//        String password = adminLoginRequestVO.getPassword();
        AdminLoginRequestDTO adminLoginRequestDTO = BeanUtil.copyProperties(adminLoginRequestVO, AdminLoginRequestDTO.class);
        BaseLoginVO<BaseInfoDTO> login = adminFeign.login(adminLoginRequestDTO);
        BaseInfoDTO baseInfoDTO = login.getInfoVO();
        String token = login.getToken();
        if(ObjectUtil.isEmpty(login)||ObjectUtil.hasEmpty(token, baseInfoDTO)){
            throw new MyWebException(AdminExceptionEnum.PASSSWORD_ACCOUNT_ERROR);
        }
        BaseInfoVO baseInfoVO = BeanUtil.copyProperties(baseInfoDTO, BaseInfoVO.class);
        BaseLoginVO<BaseInfoVO> baseInfoVOBaseLoginVO = new BaseLoginVO<>();
        baseInfoVOBaseLoginVO.setToken(token);
        baseInfoVOBaseLoginVO.setInfoVO(baseInfoVO);
        return ResponseEntity.success(baseInfoVOBaseLoginVO);
    }
}
