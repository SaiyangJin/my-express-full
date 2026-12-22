package com.github.computer114514.web.manager.service.impl.courier;

import cn.hutool.core.bean.BeanUtil;

import cn.hutool.core.util.ObjectUtil;
import com.github.computer114514.common.dto.BasePageDTO;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.exception.MyWebException;
import com.github.computer114514.common.vo.BasePageVO;

import com.github.computer114514.courier.api.feign.CourierFeign;
import com.github.computer114514.courier.domain.dto.courier.CourierCreateDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierDTO;
import com.github.computer114514.courier.domain.dto.courier.CourierUpdateDTO;
import com.github.computer114514.courier.domain.enums.OrganManagerExceptionEnum;
import com.github.computer114514.organ.api.feign.OrganFeign;
import com.github.computer114514.organ.domain.dto.OrganDTO;
import com.github.computer114514.web.manager.service.courier.CourierManagerService;
import com.github.computer114514.web.manager.vo.courier.CourierCreateVO;
import com.github.computer114514.web.manager.vo.courier.CourierUpdateVO;
import com.github.computer114514.web.manager.vo.courier.CourierVO;
import com.github.computer114514.web.manager.vo.organ.OrganInfoVO;
import jakarta.annotation.Resource;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CourierManagerWebServiceImpl implements CourierManagerService {

    @Resource
    private CourierFeign courierFeign;
@Resource
private OrganFeign organFeign;

    @Override
    public BasePageVO<CourierVO> getCourierList(BasePageRequestDTO basePageRequestDTO) {
        //1,处理dto，发送请求获得courier数据
        BasePageDTO<CourierDTO> courierList = courierFeign.getCourierList(basePageRequestDTO);

        //2,处理数据为前端的vo
        List<CourierDTO> records = courierList.getList();
        List<CourierVO> list = records.stream().map(one -> {
            CourierVO courierVO = BeanUtil.copyProperties(one, CourierVO.class);
            OrganInfoVO organInfoVO = new OrganInfoVO();
            organInfoVO.setId(one.getOrganBid());
            OrganDTO organDTO = organFeign.getById(one.getOrganBid());
            organInfoVO.setName(organDTO.getName());
            organInfoVO.setCoordinate(organDTO.getLongitude()+","+organDTO.getLatitude());
            courierVO.setOrganInfoVO(organInfoVO);
            courierVO.setOnDuty(one.getCourierOnDutyEnum().getCode());
            return courierVO;
        }).toList();
        //3,封装返回
        BasePageVO<CourierVO> courierVOBasePageVO = new BasePageVO<>();
        courierVOBasePageVO.setList(list);
        courierVOBasePageVO.setCount(courierList.getCount());
        return courierVOBasePageVO;
    }

    @Override
    public void create(CourierCreateVO courierCreateVO) {
        //1，检查id正确性
        Long organBid = courierCreateVO.getOrganBid();
        OrganDTO organDTO = organFeign.getById(organBid);
        if(ObjectUtil.isEmpty(organDTO)){
            //机构如果为空，说明传入的不对啊
            throw new MyWebException(OrganManagerExceptionEnum.ORGAN_NOT_FOUND);
        }

        //2，处理之后直接发送就行
        CourierCreateDTO courierCreateDTO = BeanUtil.copyProperties(courierCreateVO, CourierCreateDTO.class);
        courierFeign.create(courierCreateDTO);
    }

    @Override
    public void updateCourier(CourierUpdateVO courierUpdateVO) {
        CourierUpdateDTO courierUpdateDTO = BeanUtil.copyProperties(courierUpdateVO, CourierUpdateDTO.class);
        courierFeign.updateCourier(courierUpdateDTO);
    }

    @Override
    public void delete(Long id) {
        courierFeign.deleteCourier(id);
    }


}
