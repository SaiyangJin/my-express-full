package com.github.computer114514.user.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.enums.AuthExceptionEnum;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.JwtUtils.JwtUtil;
import com.github.computer114514.user.api.feign.UserFeign;
import com.github.computer114514.user.domain.dto.UserBaseInfoDTO;
import com.github.computer114514.user.domain.dto.UserInfoDTO;
import com.github.computer114514.user.domain.dto.UserLoginDTO;
import com.github.computer114514.user.domain.dto.UserLoginResponseDTO;
import com.github.computer114514.user.service.entity.UserEntity;
import com.github.computer114514.user.service.mapper.UserMapper;
import com.github.computer114514.user.service.service.UserService;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, UserEntity> implements UserService {
    @Resource
    private JwtUtil<UserBaseInfoDTO> jwtUtil;
    @Override
    public UserLoginResponseDTO login(UserLoginDTO userLoginDTO) {
        AuthExceptionEnum accountPasswordError = AuthExceptionEnum.ACCOUNT_PASSWORD_ERROR;
        //1,获取账号密码
        String account = userLoginDTO.getAccount();

        //1.5如果账密不正确，那就返回错误
        if((account.contains(" ")||userLoginDTO.getPassword().contains(" "))
                ||(account.length()>20||account.length()<5)){
            throw new MyWebException(accountPasswordError);
        }
        //2,查找账号，如果不存在直接返回错误值
        UserEntity userEntity = lambdaQuery().eq(UserEntity::getAccount, account).one();
        if(ObjectUtil.isEmpty(userEntity)){
            throw new MyWebException(accountPasswordError);

        }
        //3,查到到，用密码加盐 加密
        String salt = userEntity.getSalt();
        String md5 = DigestUtil.md5Hex(userLoginDTO.getPassword() + salt);
        ;
        //4,和数据库的密码比对
        String password = userEntity.getPassword();
        //5,比对失败，返回密码错误
        if(!StrUtil.equals(md5,password)){
            throw new MyWebException(accountPasswordError);
        }
        //6,成功，生成token，封装实体类一并返回
        UserInfoDTO userInfoVO = new UserInfoDTO();
        userInfoVO.setName(userEntity.getUserName());
        userInfoVO.setAccount(userEntity.getAccount());
        userInfoVO.setPhone(userEntity.getPhoneNumber());
        userInfoVO.setId(userEntity.getId());
        String token=null;
        try {
            UserBaseInfoDTO userBaseInfoDTO = BeanUtil.copyProperties(userEntity, UserBaseInfoDTO.class);
            userBaseInfoDTO.setPhone(userEntity.getPhoneNumber());
            userBaseInfoDTO.setName(userEntity.getUserName());
            token = jwtUtil.generateToken(userBaseInfoDTO);
        } catch (Exception e) {
            //7,token生成如果失败，直接抛异常，全局异常处理器处理后，返回给前端。
            throw new MyException("生成Token异常!错误信息:"+e.getMessage());
        }
        //8，封装最后的login vo返回
        UserLoginResponseDTO userLoginResponseDTO = new UserLoginResponseDTO();
        userLoginResponseDTO.setInfoVO(userInfoVO);
        userLoginResponseDTO.setToken(token);

        return userLoginResponseDTO;
    }

    @Override
    public UserBaseInfoDTO getByUserId(Long userId) {

        UserEntity byId = getById(userId);

        UserBaseInfoDTO userBaseInfoDTO = BeanUtil.copyProperties(byId, UserBaseInfoDTO.class);
        userBaseInfoDTO.setName(byId.getUserName());
        userBaseInfoDTO.setPhone(byId.getPhoneNumber());

        return userBaseInfoDTO;
    }
}
