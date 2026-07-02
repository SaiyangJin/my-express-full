package com.github.computer114514.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.entity.ResponseEntity;
import com.github.computer114514.domian.entity.CourierEntity;
import com.github.computer114514.dto.UserInfoDTO;
import com.github.computer114514.dto.courier.CourierLoginDTO;
import com.github.computer114514.enums.LoginExceptionEnum;
import com.github.computer114514.exception.MyWebException;
import com.github.computer114514.mapper.CourierMapper;
import com.github.computer114514.service.CourierService;
import com.github.computer114514.utils.JwtUtil;
import com.github.computer114514.vo.courierEnd.CourierBaseInfoVO;
import com.github.computer114514.vo.courierEnd.CourierBaseLoginVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

@Service
public class CourierServiceImpl  extends ServiceImpl<CourierMapper, CourierEntity> implements CourierService {
    @Resource
    private JwtUtil jwtUtil;
    @Override
    public CourierBaseLoginVO login(CourierLoginDTO courierLoginDTO) {
        LoginExceptionEnum accountPasswordError = LoginExceptionEnum.ACCOUNT_PASSWORD_ERROR;
//        UserExceptionEnum userAccountPasswordError = UserExceptionEnum.USER_ACCOUNT_PASSWORD_ERROR;
        //1,获取账号密码
        String account = courierLoginDTO.getAccount();

        //1.5如果账密不正确，那就返回错误
        if((account.contains(" ")||courierLoginDTO.getPassword().contains(" "))
                ||(account.length()>20||account.length()<5)){
//            return ResponseEntity.error(accountPasswordError.getValue()
//                    ,accountPasswordError.getCode());
            throw new MyWebException(LoginExceptionEnum.ACCOUNT_PASSWORD_ERROR);
        }
        //2,查找账号，如果不存在直接返回错误值
        CourierEntity courierEntity = lambdaQuery().eq(CourierEntity::getAccount, account).one();
        if(ObjectUtil.isEmpty(courierEntity)){
            throw new MyWebException(LoginExceptionEnum.ACCOUNT_PASSWORD_ERROR);

        }
        //3,查到到，用密码加盐 加密
        String salt = courierEntity.getSalt();
        String md5 = DigestUtil.md5Hex(courierLoginDTO.getPassword() + salt);
        ;
        //4,和数据库的密码比对
        String password = courierEntity.getPassword();
        //5,比对失败，返回密码错误
        if(!StrUtil.equals(md5,password)){
            throw new MyWebException(LoginExceptionEnum.ACCOUNT_PASSWORD_ERROR);
        }

        //6,成功，生成token，封装实体类一并返回
        CourierBaseInfoVO courierInfoVO = new CourierBaseInfoVO();
        courierInfoVO.setUserName(courierEntity.getName());
        courierInfoVO.setAccount(courierEntity.getAccount());
        courierInfoVO.setPhoneNumber(courierEntity.getPhone());
        courierInfoVO.setId(courierEntity.getId());
        courierInfoVO.setImage(courierEntity.getAppImage());
        String token=null;
        try {
            UserInfoDTO userInfoDTO = BeanUtil.copyProperties(courierEntity, UserInfoDTO.class);
            token = jwtUtil.generateToken(userInfoDTO);
        } catch (Exception e) {
            //7,token生成如果失败，直接抛异常，这里就是业务异常了。
            throw new RuntimeException(e);
        }
        //8，封装最后的login vo返回
        CourierBaseLoginVO courierLoginVO = new CourierBaseLoginVO();
        courierLoginVO.setToken(token);
        courierLoginVO.setInfoVO(courierInfoVO);

        return courierLoginVO;
    }
}
