package com.github.computer114514.web.manager.service.impl.courier;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.CoordinateDTO;

import com.github.computer114514.scope.api.feign.ScopeFeign;
import com.github.computer114514.scope.domain.dto.CourierScopeDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeQueryDTO;
import com.github.computer114514.scope.domain.dto.CourierScopeSaveDTO;
import com.github.computer114514.web.manager.service.courier.CourierScopeService;
import com.github.computer114514.web.manager.vo.mongo.CourierScopeSaveVO;
import com.github.computer114514.web.manager.vo.mongo.CourierScopeVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourierScopeWebServiceImpl implements CourierScopeService {
    @Resource
    private ScopeFeign scopeFeign;

    @Override
    public void save(CourierScopeSaveVO courierScopeSaveVO) {
        CourierScopeSaveDTO courierScopeSaveDTO = BeanUtil.copyProperties(courierScopeSaveVO, CourierScopeSaveDTO.class);
        scopeFeign.saveCourier(courierScopeSaveDTO);
    }

    @Override
    public CourierScopeVO getByCourierId(Long courierId) {
        //反请求获取作业范围
        CourierScopeQueryDTO courierScopeQueryDTO= scopeFeign.getByCourierId(courierId);

        return BeanUtil.copyProperties(courierScopeQueryDTO, CourierScopeVO.class);

    }

    @Override
    public void deleteByCourierID(Long courierId) {
        scopeFeign.deleteByCourierID(courierId);
    }
}
