package com.github.computer114514.dispatch.service.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.exception.MyException;
import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.dispatch.api.feign.DispatchFeign;
import com.github.computer114514.dispatch.domain.enums.DispatchExceptionEnum;
import com.github.computer114514.driver.api.feign.DriverFeign;
import com.github.computer114514.driver.domain.dto.DriverDTO;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DispatchFeignImpl implements DispatchFeign {
    @Resource
    private OrganFeign organFeign;
    @Resource
    private DriverFeign driverFeign;
    @Override
    public DriverDTO getRelaxestDriver(Long organId) {
        OrganDTO organDTO = organFeign.getById(organId);
        if(ObjectUtil.isEmpty(organDTO)){
            throw new MyException(DispatchExceptionEnum.ORGAN_NOT_FOUND);
        }
        //1,找到当前机构的快递员们。
        List<DriverDTO> driverDTOS=driverFeign.getRelaxDriverList(organId);
        //2,根据调度策略找到最空闲的。
        //3,然后返回就是了
        return driverDTOS.get(0);
    }
}
