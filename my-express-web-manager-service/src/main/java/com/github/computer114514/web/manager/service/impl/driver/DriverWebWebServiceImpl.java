package com.github.computer114514.web.manager.service.impl.driver;

import cn.hutool.core.bean.BeanUtil;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.driver.domain.dto.DriverCreateDTO;
import com.github.computer114514.driver.domain.dto.DriverDTO;
import com.github.computer114514.driver.domain.dto.DriverUpdateDTO;
import com.github.computer114514.driver.api.feign.DriverFeign;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.web.manager.service.driver.DriverWebService;
import com.github.computer114514.web.manager.vo.driver.DriverCreateVO;
import com.github.computer114514.web.manager.vo.driver.DriverUpdateVO;
import com.github.computer114514.web.manager.vo.driver.DriverVO;
import com.github.computer114514.web.manager.vo.organ.OrganInfoVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DriverWebWebServiceImpl implements DriverWebService {
    @Resource
    private DriverFeign driverFeign;
    @Resource
    private OrganFeign organFeign;
    @Override
    public void create(DriverCreateVO driverCreateVO) {
        DriverCreateDTO driverCreateDTO = BeanUtil.copyProperties(driverCreateVO, DriverCreateDTO.class);
        driverFeign.create(driverCreateDTO);
    }

    @Override
    public void updateCourier(DriverUpdateVO driverUpdateVO) {
        DriverUpdateDTO driverCreateDTO = BeanUtil.copyProperties(driverUpdateVO, DriverUpdateDTO.class);
        driverFeign.update(driverCreateDTO);
    }

    @Override
    public void delete(Long id) {
        driverFeign.delete(id);
    }
    @Override
    public BasePageVO<DriverVO> getCourierList(BasePageRequestDTO basePageRequestDTO) {
        BasePageDTO<DriverDTO> res = driverFeign.getList(basePageRequestDTO);
        List<DriverDTO> driverDTOS= res.getList();
        List<DriverVO> list = driverDTOS.stream().map(one ->
                {
                    DriverVO driverVO = BeanUtil.copyProperties(one, DriverVO.class);
                    driverVO.setOrganInfoVO(
                            BeanUtil.copyProperties(organFeign.getById(one.getOrganId()), OrganInfoVO.class)
                    );
                    return driverVO;
                }
        ).toList();

        BasePageVO<DriverVO> driverVOBasePageVO = new BasePageVO<>();
        driverVOBasePageVO.setList(list);
        driverVOBasePageVO.setCount(res.getCount());
        return driverVOBasePageVO;
    }
}
