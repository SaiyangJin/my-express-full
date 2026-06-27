package com.github.computer114514.service.impl.manager.courier;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.domian.entity.CourierEntity;
import com.github.computer114514.dto.courier.CourierInfoDTO;
import com.github.computer114514.dto.manager.courier.CourierCreateDTO;
import com.github.computer114514.dto.manager.courier.CourierPageDTO;
import com.github.computer114514.dto.manager.courier.CourierUpdateDTO;
import com.github.computer114514.mapper.CourierMapper;
import com.github.computer114514.service.manager.courier.CourierManagerService;
import com.github.computer114514.service.manager.organ.OrganService;
import com.github.computer114514.service.neo4j.AgencyService;
import com.github.computer114514.vo.manager.courier.CourierVO;
import com.github.computer114514.vo.manager.courier.OrganInfoVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;
import org.springframework.util.DigestUtils;

import java.util.List;

import static org.apache.naming.SelectorContext.prefix;

@Service
public class courierManagerServiceImpl extends ServiceImpl<CourierMapper, CourierEntity> implements CourierManagerService  {
@Resource
private CourierMapper courierMapper;
@Resource
private OrganService organService;
private String account_prefix="my_";
    @Override
    public BasePageVO<CourierVO> getCourierList(CourierPageDTO courierPageDTO) {
        Integer pageNum = courierPageDTO.getPageNum();
        Integer pageSize = courierPageDTO.getPageSize();
        Page<CourierEntity> courierVOPage = new Page<>(pageNum,pageSize);
        LambdaQueryWrapper<CourierEntity> courierEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();

        Page<CourierEntity> courierEntityPage = courierMapper.selectPage(courierVOPage, courierEntityLambdaQueryWrapper);

        List<CourierEntity> records = courierEntityPage.getRecords();
        List<CourierVO> list = records.stream().map(one -> {
            CourierVO courierVO = BeanUtil.copyProperties(one, CourierVO.class);
            OrganInfoVO organInfoVO = new OrganInfoVO();
            organInfoVO.setId(one.getOrganBid());
            organInfoVO.setOrganName(organService.getById(one.getOrganBid()).getName());
            courierVO.setOrganInfoVO(organInfoVO);
            return courierVO;
        }).toList();

        BasePageVO<CourierVO> courierVOBasePageVO = new BasePageVO<>();

        courierVOBasePageVO.setList(list);
        courierVOBasePageVO.setCount(records.size());
        return courierVOBasePageVO;
    }

    @Override
    public boolean create(CourierCreateDTO courierCreateDTO) {
        //创建逻辑
        CourierEntity courierEntity = BeanUtil.copyProperties(courierCreateDTO, CourierEntity.class);
        //生成账号
        String account=account_prefix+ RandomUtil.randomString(6);
        //生成盐值
        String salt = RandomUtil.randomString(10);
        //生成密码
        String password =DigestUtil.md5Hex(courierCreateDTO.getPassword() + salt);
        //保存返回
        courierEntity.setAccount(account);
        courierEntity.setPassword(password);
        courierEntity.setSalt(salt);

        return save(courierEntity);
    }

    @Override
    public boolean updateCourier(CourierUpdateDTO courierUpdateDTO) {

        //1,查出id对应的运递员
        CourierEntity courierEntity = getById(courierUpdateDTO.getId());
        if(ObjectUtil.isEmpty(courierEntity)){
            return false;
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
        return update(courierEntityLambdaUpdateWrapper);
    }



}
