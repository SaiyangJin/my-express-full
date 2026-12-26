package com.github.computer114514.driver.service.service.impl;

import cn.hutool.captcha.CaptchaUtil;
import cn.hutool.captcha.CircleCaptcha;
import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.util.ObjectUtil;
import cn.hutool.core.util.RandomUtil;
import cn.hutool.core.util.StrUtil;
import cn.hutool.crypto.digest.DigestUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.github.computer114514.common.dto.BaseInfoDTO;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.enums.AuthExceptionEnum;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.utils.HolderUtil;
import com.github.computer114514.common.utils.JwtUtils.JwtUtil;
import com.github.computer114514.common.vo.BaseLoginVO;
import com.github.computer114514.driver.domain.dto.*;
import com.github.computer114514.driver.domain.enums.DriverExceptionEnum;
import com.github.computer114514.driver.domain.enums.DriverManagerExceptionEnum;
import com.github.computer114514.driver.domain.enums.DriverStatusEnum;
import com.github.computer114514.driver.service.entity.DriverEntity;
import com.github.computer114514.driver.service.mapper.DriverMapper;
import com.github.computer114514.driver.service.service.DriverService;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
@Slf4j
public class DriverServiceImpl extends ServiceImpl<DriverMapper, DriverEntity> implements DriverService {
    private final String ACCOUNT_PREFIX="MYD_";
    private final String CAPTCHA_PREFIX="driver:captcha:";
    /**
     * 验证码防抖 key 前缀，完整 key = driver:captcha:debounce:{sign}
     */
    private final String CAPTCHA_DEBOUNCE_PREFIX="driver:captcha:debounce:";
    /**
     * 同一 sign 获取验证码的最小间隔（秒）
     */
    private final long CAPTCHA_DEBOUNCE_SECONDS=1;
    @Resource
    private StringRedisTemplate stringRedisTemplate;
    @Resource
    private HolderUtil<BaseInfoDTO> holderUtil;
    @Resource
    private JwtUtil<DriverBaseInfoDTO> jwtUtil;
    @Override
    public void create(DriverCreateDTO driverCreateDTO) {
        //1,基础字段

        DriverEntity driver = BeanUtil.copyProperties(driverCreateDTO, DriverEntity.class);
        //2,密码字段
        String account=ACCOUNT_PREFIX+ RandomUtil.randomString(6);
        //生成盐值
        String salt = RandomUtil.randomString(10);
        //调味之后的密码
        String password = DigestUtil.md5Hex(driverCreateDTO.getPassword() + salt);
        //封装保存
        driver.setCreateTime(LocalDateTime.now());
        driver.setUpdateTime(LocalDateTime.now());
        driver.setIsDeleted(0);
        driver.setAccount(account);
        driver.setSalt(salt);
        driver.setStatus(DriverStatusEnum.RELAX);
        driver.setPassword(password);
        save(driver);
    }

    @Override
    public void update(DriverUpdateDTO driverUpdateDTO) {
        //1,查出id对应的运递员
        DriverEntity driverEntity = getById(driverUpdateDTO.getId());
        if(ObjectUtil.isEmpty(driverEntity)){
            //用户不存在,可以预测的结果
            throw new MyWebException(DriverManagerExceptionEnum.DRIVER_NOT_FOUND);
        }
        LambdaUpdateWrapper<DriverEntity> courierEntityLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
        String name = driverUpdateDTO.getName();
        Long organId = driverUpdateDTO.getOrganId();
        String phone = driverUpdateDTO.getPhone();
        DriverStatusEnum status = driverUpdateDTO.getStatus();
        courierEntityLambdaUpdateWrapper.eq(DriverEntity::getId, driverUpdateDTO.getId())
                .set(ObjectUtil.isNotEmpty(name), DriverEntity::getName, name)
                .set(ObjectUtil.isNotEmpty(organId), DriverEntity::getOrganId, organId)
                .set(ObjectUtil.isNotEmpty(phone), DriverEntity::getPhone, phone)
                .set(ObjectUtil.isNotEmpty(status), DriverEntity::getStatus, status);
        //3，更新
        update(courierEntityLambdaUpdateWrapper);
    }

    @Override
    public void delete(Long id) {
        DriverEntity driver = getById(id);
        if(ObjectUtil.isEmpty(driver)){
            throw new MyWebException(DriverManagerExceptionEnum.DRIVER_NOT_FOUND);
        }
        removeById(driver);
    }

    @Override
    public BasePageDTO<DriverDTO> getList(BasePageRequestDTO basePageRequestDTO) {
        Integer pageNum = basePageRequestDTO.getPageNum();
        Integer pageSize = basePageRequestDTO.getPageSize();
        Page<DriverEntity> courierVOPage = new Page<>(pageNum,pageSize);
        LambdaQueryWrapper<DriverEntity> courierEntityLambdaQueryWrapper = new LambdaQueryWrapper<>();

        Page<DriverEntity> courierEntityPage = page(courierVOPage, courierEntityLambdaQueryWrapper);


        List<DriverDTO> list = courierEntityPage.getRecords().stream().map(one -> BeanUtil.copyProperties(one, DriverDTO.class)).toList();
        return new BasePageDTO<>(courierEntityPage.getTotal(), list);
    }
    @Override
    public String getCaptcha(String sign) {
        //防抖：同一 sign 5 秒内只允许获取一次验证码
        String debounceKey = CAPTCHA_DEBOUNCE_PREFIX + sign;
        Boolean acquired = null;
        try {
            //SET NX PX：抢到 key 才继续生成
            acquired = stringRedisTemplate.opsForValue()
                    .setIfAbsent(debounceKey, "1", Duration.ofSeconds(CAPTCHA_DEBOUNCE_SECONDS));
        } catch (Exception e) {
            //防抖只是保护措施，Redis 异常时不阻断获取验证码
            log.warn("验证码防抖 Redis 异常，跳过防抖, sign={}", sign, e);
        }
        if (Boolean.FALSE.equals(acquired)) {
            throw new MyException("验证码获取过于频繁，请稍后再试");
        }
        try {
            //1,生成验证码
            CircleCaptcha circleCaptcha = CaptchaUtil.createCircleCaptcha(200, 100);
            //2,保存到redis
            String redisCaptchaKey = CAPTCHA_PREFIX + sign;
            log.info("将验证码:{}存入Redis数据库",circleCaptcha.getCode());
            stringRedisTemplate.opsForValue().set(redisCaptchaKey,circleCaptcha.getCode(),1, TimeUnit.MINUTES);

            //3,返回前端
            return circleCaptcha.getImageBase64();
        } catch (RuntimeException e) {
            //生成/写入失败时释放防抖 key，允许立即重试
            if (Boolean.TRUE.equals(acquired)) {
                try {
                    stringRedisTemplate.delete(debounceKey);
                } catch (Exception ex) {
                    log.warn("验证码失败后释放防抖键失败, sign={}", sign, ex);
                }
            }
            throw e;
        }
    }

    @Override
    public BaseLoginVO<DriverBaseInfoDTO> login(DriverLoginRequestDTO driverLoginRequestDTO) {
        //终于进到这里了

        //1,处理校验数据（包含验证码）
        String code = driverLoginRequestDTO.getCode();
        String sign = driverLoginRequestDTO.getSign();
        String account = driverLoginRequestDTO.getAccount();
        //2,校验验证码
        String key = CAPTCHA_PREFIX + sign;
        String s = stringRedisTemplate.opsForValue().get(key);
        if(ObjectUtil.notEqual(code,s)){
            throw new MyWebException(DriverManagerExceptionEnum.CODE_ERROR);
        }
        //验证码通过，无论密码如何，都要直接删除
        stringRedisTemplate.delete(key);
        //3,校验密码
        DriverEntity driverEntity = lambdaQuery().eq(DriverEntity::getAccount, account).one();
        if(ObjectUtil.isEmpty(driverEntity)){
            throw new MyWebException(AuthExceptionEnum.ACCOUNT_PASSWORD_ERROR);
        }
        String salt = driverEntity.getSalt();
        String md5 = DigestUtil.md5Hex(driverLoginRequestDTO.getPassword() + salt);
        String password = driverEntity.getPassword();
        if(!StrUtil.equals(md5,password)){
            throw new MyWebException(AuthExceptionEnum.ACCOUNT_PASSWORD_ERROR);
        }
        //4，生成token
        DriverBaseInfoDTO driverBaseInfoDTO = BeanUtil.copyProperties(driverEntity, DriverBaseInfoDTO.class);
        String token = jwtUtil.generateToken(driverBaseInfoDTO);

        BaseLoginVO<DriverBaseInfoDTO> driverBaseInfoDTOBaseLoginVO = new BaseLoginVO<>();
        driverBaseInfoDTOBaseLoginVO.setToken(token);
        driverBaseInfoDTOBaseLoginVO.setInfoVO(driverBaseInfoDTO);

        return driverBaseInfoDTOBaseLoginVO;
    }





    @Override
    public void setDriverStatus(Long driverId,DriverStatusEnum driverStatusEnum) {
        DriverStatusEnum necessaryStatus= switch (driverStatusEnum){
            case PREPARING -> DriverStatusEnum.RELAX;
            case TRANSPORTING -> DriverStatusEnum.PREPARING;
            default -> driverStatusEnum;
        };

        boolean update = lambdaUpdate().eq(DriverEntity::getId, driverId)
                .set(DriverEntity::getStatus, driverStatusEnum)
                .eq(DriverEntity::getStatus,necessaryStatus)
                .update();
        if (!update) {
            throw new MyWebException(DriverExceptionEnum.DRIVER_STATUS_ERROR);
        }
    }
    @Override
    public List<Long> getRelaxDriverList(Long organId) {
        List<Long> driverIds = lambdaQuery()
                .eq(DriverEntity::getStatus, DriverStatusEnum.RELAX)
                .eq(DriverEntity::getOrganId, organId)
                .select(DriverEntity::getId)
                .list()
                .stream()
                .map(DriverEntity::getId)
                .toList();

        //调度策略
        return driverIds;
    }
    @Override
    public Long getRelaxestDriver(Long startOrganId) {
        //重试三次
        int count=3;
        while(count-->0){
            List<Long> driverIds = lambdaQuery()
                    .eq(DriverEntity::getStatus, DriverStatusEnum.RELAX)
                    .eq(DriverEntity::getOrganId, startOrganId)
                    .select(DriverEntity::getId)
                    .list()
                    .stream()
                    .map(DriverEntity::getId)
                    .toList();
            if(CollUtil.isEmpty(driverIds))   {
                return null;
            }
            int randomIndex = RandomUtil.randomInt(0, driverIds.size());
            //获取到随机的一名司机
            Long driverId = driverIds.get(randomIndex);
            //更新状态，乐观锁！说起来你可能不信，这就实现乐观锁了，要件1是状态条件保存一次更新才能成功，要件2是结果，必须判断结果来看到底成不成功
            boolean result = lambdaUpdate()
                    .eq(DriverEntity::getId, driverId)
                    .eq(DriverEntity::getStatus, DriverStatusEnum.RELAX)
                    .set(DriverEntity::getStatus, DriverStatusEnum.PREPARING)
                    .update();
            log.info("实例[{}] 抢司机 driverId={}, 结果={}",
                    System.getProperty("server.port"), driverId, result);
            if (result) {
                return driverId;
            }
        }
        return null;
    }

    @Override
    public DriverDTO getDriverById(Long driverId) {
        return BeanUtil.copyProperties(getById(driverId), DriverDTO.class);
    }
}
