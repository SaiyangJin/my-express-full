package com.github.computer114514.service.manager.courier;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.domian.entity.CourierEntity;
import com.github.computer114514.dto.manager.courier.CourierCreateDTO;
import com.github.computer114514.dto.manager.courier.CourierPageDTO;
import com.github.computer114514.dto.manager.courier.CourierUpdateDTO;
import com.github.computer114514.vo.manager.courier.CourierVO;

import java.util.List;

public interface CourierManagerService extends IService<CourierEntity> {
    BasePageVO<CourierVO> getCourierList(CourierPageDTO courierPageDTO);

    boolean create(CourierCreateDTO courierCreateDTO);

    boolean updateCourier(CourierUpdateDTO courierUpdateDTO);
}
