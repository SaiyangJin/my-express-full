package com.github.computer114514.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ByteUtil;
import cn.hutool.core.util.ObjUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.domian.entity.UserEntity;
import com.github.computer114514.dto.UserInfoDTO;
import com.github.computer114514.dto.UserLoginDTO;
import com.github.computer114514.enums.UserExceptionEnum;
import com.github.computer114514.mapper.UserMapper;
import com.github.computer114514.service.AuthService;
import com.github.computer114514.utils.JwtUtil;
import com.github.computer114514.vo.UserInfoVO;
import com.github.computer114514.vo.UserLoginVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.nio.charset.StandardCharsets;

@Service
public class AuthServiceImpl extends ServiceImpl<UserMapper, UserEntity> implements AuthService {
@Resource
private JwtUtil jwtUtil;
    @Override
    public ResponseEntity<UserLoginVO> login(UserLoginDTO userLoginDTO) {
        UserExceptionEnum userAccountPasswordError = UserExceptionEnum.USER_ACCOUNT_PASSWORD_ERROR;
        int code = userAccountPasswordError.getCode();
        String msg = userAccountPasswordError.getMsg();
        //1,获取账号密码
        String account = userLoginDTO.getAccount();

        //1.5如果账密不正确，那就返回错误
        if((account.contains(" ")||userLoginDTO.getPassword().contains(" "))
                ||(account.length()>20||account.length()<5)){
            return ResponseEntity.error(userAccountPasswordError.getMsg()
                    ,userAccountPasswordError.getCode());
        }
        //2,查找账号，如果不存在直接返回错误值
        UserEntity userEntity = lambdaQuery().eq(UserEntity::getAccount, account).one();
        if(ObjectUtil.isEmpty(userEntity)){
            return ResponseEntity.error(userAccountPasswordError.getMsg()
                    ,userAccountPasswordError.getCode());
        }
        //3,查到到，用密码加盐 加密
        String salt = userEntity.getSalt();
        String md5 = DigestUtil.md5Hex(userLoginDTO.getPassword() + salt);
        ;
        //4,和数据库的密码比对
        String password = userEntity.getPassword();
        //5,比对失败，返回密码错误
        if(!StrUtil.equals(md5,password)){
            return  ResponseEntity.error(userAccountPasswordError.getMsg()
                    ,userAccountPasswordError.getCode());
        }

        //6,成功，生成token，封装实体类一并返回
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setUserName(userEntity.getUserName());
        userInfoVO.setAccount(userEntity.getAccount());
        userInfoVO.setPhoneNumber(userEntity.getPhoneNumber());
        userInfoVO.setId(userEntity.getId());
        String token=null;
        try {
            UserInfoDTO userInfoDTO = BeanUtil.copyProperties(userEntity, UserInfoDTO.class);
            token = jwtUtil.generateToken(userInfoDTO);
        } catch (Exception e) {
            //7,token生成如果失败，直接抛异常，全局异常处理器处理后，返回给前端。
            throw new RuntimeException(e);
        }
        //8，封装最后的login vo返回
        UserLoginVO userLoginVO = new UserLoginVO();
        userLoginVO.setToken(token);
        userLoginVO.setUserInfoVO(userInfoVO);

        return ResponseEntity.success(userLoginVO);

    }
}
