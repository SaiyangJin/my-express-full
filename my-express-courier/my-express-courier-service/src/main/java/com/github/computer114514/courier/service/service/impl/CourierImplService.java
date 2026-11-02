package com.github.computer114514.courier.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.date.LocalDateTimeUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.enums.AuthExceptionEnum;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.JwtUtils.JwtUtil;
import com.github.computer114514.courier.service.service.CourierService;
import com.github.computer114514.courier.domain.dto.courier.CourierBaseInfoDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierDTO;
import com.github.computer114514.courier.domain.dto.login.CourierLoginRequestDTO;
import com.github.computer114514.courier.domain.dto.login.CourierLoginResponseDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierCreateDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierUpdateDTO;
import com.github.computer114514.courier.domain.enums.CourierManagerExceptionEnum;
import com.github.computer114514.courier.domain.enums.CourierOnDutyEnum;
import com.github.computer114514.courier.domain.enums.OrganManagerExceptionEnum;

import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.courier.service.entity.CourierEntity;
import com.github.computer114514.courier.service.mapper.CourierMapper;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;


@Service
public class CourierImplService extends ServiceImpl<CourierMapper, CourierEntity>
        implements CourierService {
    @Resource
    private JwtUtil jwtUtil;
    @Resource
    private OrganFeign organFeign;
    private final String account_prefix="my_";
    @Autowired
    private CourierMapper courierMapper;

    @Override
    public CourierLoginResponseDTO login(CourierLoginRequestDTO courierLoginRequestDTO) {
        //1,获取账号密码
        String account = courierLoginRequestDTO.getAccount();

        //1.5如果账密不正确，那就返回错误
        if((account.contains(" ")||courierLoginRequestDTO.getPassword().contains(" "))
                ||(account.length()>20||account.length()<5)){
            throw new MyWebException(AuthExceptionEnum.ACCOUNT_PASSWORD_ERROR);
        }
        //2,查找账号，如果不存在直接返回错误值
        CourierEntity courierEntity = lambdaQuery().eq(CourierEntity::getAccount, account).one();
        if(ObjectUtil.isEmpty(courierEntity)){
            throw new MyWebException(AuthExceptionEnum.ACCOUNT_PASSWORD_ERROR);

        }
        //3,查到到，用密码加盐 加密
        String salt = courierEntity.getSalt();
        String md5 = DigestUtil.md5Hex(courierLoginRequestDTO.getPassword() + salt);
        //4,和数据库的密码比对
        String password = courierEntity.getPassword();
        //5,比对失败，返回密码错误
        if(!StrUtil.equals(md5,password)){
            throw new MyWebException(AuthExceptionEnum.ACCOUNT_PASSWORD_ERROR);
        }
        //6,成功，生成token，封装实体类一并返回
        CourierBaseInfoDTO courierInfoVO = new CourierBaseInfoDTO();
        courierInfoVO.setName(courierEntity.getName());
        courierInfoVO.setAccount(courierEntity.getAccount());
        courierInfoVO.setPhone(courierEntity.getPhone());
        courierInfoVO.setId(courierEntity.getId());
        courierInfoVO.setImage(courierEntity.getAppImage());
        String token=null;
        try {
            CourierBaseInfoDTO userInfoDTO = BeanUtil.copyProperties(courierEntity, CourierBaseInfoDTO.class);
            token = jwtUtil.generateToken(userInfoDTO);
        } catch (Exception e) {
            //7,token生成如果失败，直接抛异常，这里就是业务异常了。
            throw new MyException("token生成错误!"+e.getMessage());

        }
        //8,返回封装结果
        CourierLoginResponseDTO courierLoginResponseDTO = new CourierLoginResponseDTO();
        courierLoginResponseDTO.setInfoVO(courierInfoVO);
        courierLoginResponseDTO.setToken(token);
        return courierLoginResponseDTO;
    }

    @Override
    public BasePageDTO<CourierDTO> getCourierList(BasePageRequestDTO basePageRequestDTO) {
        Integer pageNum = basePageRequestDTO.getPageNum();
        Integer pageSize = basePageRequestDTO.getPageSize();
        //这边是执行分页查询，这边要做延迟关联
        //0,查一次所有数据
        long total = count();
        //1,查出id列表
        List<Long> courierIdList=courierMapper.getCourierIdListByPage((pageNum-1)*pageSize,pageSize);
        //2,回表查出列表来
        if(CollUtil.isEmpty(courierIdList)){
            return new BasePageDTO<>(total, CollUtil.newArrayList());
        }
        List<CourierEntity> courierEntityList = listByIds(courierIdList);
        //3，按时间排序！因为listByIds排出来是乱的
        List<CourierDTO> list = courierEntityList.stream()
                //按时间倒序，新的在前面
                .sorted(Comparator.comparing(CourierEntity::getUpdateTime,Comparator.reverseOrder())
                        .thenComparing(CourierEntity::getId,Comparator.reverseOrder()))
                .map(one -> BeanUtil.copyProperties(one, CourierDTO.class)).toList();

        BasePageDTO<CourierDTO> courierDTOBasePageDTO = new BasePageDTO<>();
        courierDTOBasePageDTO.setList(list);
        courierDTOBasePageDTO.setCount(total);

        return courierDTOBasePageDTO;
    }

    @Override
    public void create(CourierCreateDTO courierCreateDTO) {
        Long organBid = courierCreateDTO.getOrganBid();
        OrganDTO organDTO = organFeign.getById(organBid);
        if(ObjectUtil.isEmpty(organDTO)){
            //机构如果为空，说明传入的不对啊
            throw new MyWebException(OrganManagerExceptionEnum.ORGAN_NOT_FOUND);
        }
        //创建逻辑
        CourierEntity courierEntity = BeanUtil.copyProperties(courierCreateDTO, CourierEntity.class);
        //生成账号
        String account=account_prefix+ RandomUtil.randomString(6);
        //生成盐值
        String salt = RandomUtil.randomString(10);
        //生成密码
        String password = DigestUtil.md5Hex(courierCreateDTO.getPassword() + salt);
        //保存返回
        courierEntity.setAccount(account);
        courierEntity.setPassword(password);
        courierEntity.setSalt(salt);
        courierEntity.setCourierOnDutyEnum(CourierOnDutyEnum.ON_DUTY);

        save(courierEntity);
    }

    @Override
    public void updateCourier(CourierUpdateDTO courierUpdateDTO) {
        //1,查出id对应的运递员
        CourierEntity courierEntity = getById(courierUpdateDTO.getId());
        if(ObjectUtil.isEmpty(courierEntity)){
            //用户不存在,可以预测的结果
            throw new MyWebException(CourierManagerExceptionEnum.COURIER_NOT_FOUND);
        }
        String salt = courierEntity.getSalt();
//        CourierEntity courierEntity = getById(courierUpdateDTO.getId());
        //2,lambdaupdate，可以附带检查传的参数有没有空的。
        LambdaUpdateWrapper<CourierEntity> courierEntityLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        courierEntityLambdaUpdateWrapper.eq(CourierEntity::getId, courierUpdateDTO.getId())
                .set(ObjectUtil.isNotEmpty(courierUpdateDTO.getName()), CourierEntity::getName, courierUpdateDTO.getName())
                .set(ObjectUtil.isNotEmpty(courierUpdateDTO.getOrganBid()), CourierEntity::getOrganBid, courierUpdateDTO.getOrganBid())
                .set(ObjectUtil.isNotEmpty(courierUpdateDTO.getPhone()), CourierEntity::getPhone, courierUpdateDTO.getPhone())
                .set(ObjectUtil.isNotEmpty(courierUpdateDTO.getAppImage()), CourierEntity::getAppImage, courierUpdateDTO.getAppImage());
        //3，更新
        update(courierEntityLambdaUpdateWrapper);
    }

    @Override
    public List<CourierDTO> getAvailableCourierList() {
        return lambdaQuery()
                .eq(CourierEntity::getCourierOnDutyEnum, CourierOnDutyEnum.ON_DUTY)
                .select(CourierEntity::getId)
                .list().stream()
                .map(one->BeanUtil.copyProperties(one,CourierDTO.class))
                .toList();
    }

    @Override
    public CourierDTO getByCourierId(Long courierId) {
        return BeanUtil.copyProperties(lambdaQuery()
                .eq(CourierEntity::getId, courierId).one(), CourierDTO.class);
    }

    @Override
    public void deleteCourier(Long id) {
        removeById(id);
    }

}
