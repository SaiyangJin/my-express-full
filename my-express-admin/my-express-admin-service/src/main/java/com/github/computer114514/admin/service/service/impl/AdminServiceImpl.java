package com.github.computer114514.admin.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.admin.domain.dto.AdminLoginRequestDTO;
import com.github.computer114514.admin.domain.enums.AdminExceptionEnum;
import com.github.computer114514.admin.service.entity.AdminEntity;
import com.github.computer114514.admin.service.mapper.AdminMapper;
import com.github.computer114514.admin.service.service.AdminService;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.JwtUtils.JwtUtil;
import com.github.computer114514.common.vo.BaseLoginVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, AdminEntity> implements AdminService {
    @Resource
    private JwtUtil<BaseInfoDTO> jwtUtil;

    @Override
    public BaseLoginVO<BaseInfoDTO> login(AdminLoginRequestDTO adminLoginRequestDTO) {
        String password = adminLoginRequestDTO.getPassword();
        String account = adminLoginRequestDTO.getAccount();

        //1.5如果账密不正确，那就返回错误
        if((account.contains(" ")||password.contains(" "))
                ||(account.length()>20||account.length()<5)){
            throw new MyWebException(AdminExceptionEnum.PASSSWORD_ACCOUNT_ERROR);
        }
        //2,查找账号，如果不存在直接返回错误值
        AdminEntity adminEntity = lambdaQuery().eq(AdminEntity::getAccount, account).one();
        if(ObjectUtil.isEmpty(adminEntity)){
            throw new MyWebException(AdminExceptionEnum.PASSSWORD_ACCOUNT_ERROR);
        }
        //3,查到到，用密码加盐 加密
        String salt = adminEntity.getSalt();
        String md5 = DigestUtil.md5Hex(password + salt);
        ;
        //4,和数据库的密码比对
        String passwordTrue = adminEntity.getPassword();
        //5,比对失败，返回密码错误
        if(!StrUtil.equals(md5,passwordTrue)){
            throw new MyWebException(AdminExceptionEnum.PASSSWORD_ACCOUNT_ERROR);
        }
        //6,成功，生成token，封装实体类一并返回
        BaseInfoDTO adminInfoDTO = new BaseInfoDTO();
        adminInfoDTO.setName(adminEntity.getName());
        adminInfoDTO.setAccount(adminEntity.getAccount());
        adminInfoDTO.setId(adminEntity.getId());
        adminInfoDTO.setImage(adminEntity.getImage());
        String token=null;
        try {
            token = jwtUtil.generateToken(adminInfoDTO);
        } catch (Exception e) {
            //7,token生成如果失败，直接抛异常，全局异常处理器处理后。
            throw new MyException("生成Token异常!错误信息:"+e.getMessage());
        }
        //8，封装最后的login vo返回
        BaseLoginVO<BaseInfoDTO> userLoginResponseDTO = new BaseLoginVO<>();
        userLoginResponseDTO.setInfoVO(adminInfoDTO);
        userLoginResponseDTO.setToken(token);
        return userLoginResponseDTO;
    }
}
