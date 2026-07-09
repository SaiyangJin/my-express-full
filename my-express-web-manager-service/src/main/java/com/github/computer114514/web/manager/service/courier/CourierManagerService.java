package com.github.computer114514.web.manager.service.courier;

import com.baomidou.mybatisplus.extension.service.IService;
import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.web.manager.vo.courier.CourierCreateVO;
import com.github.computer114514.web.manager.vo.courier.CourierPageVO;
import com.github.computer114514.web.manager.vo.courier.CourierUpdateVO;
import com.github.computer114514.web.manager.vo.courier.CourierVO;
import jakarta.validation.constraints.NotNull;

public interface CourierManagerService {
    BasePageVO<CourierVO> getCourierList(BasePageRequestDTO basePageRequestDTO);

    void create(CourierCreateVO courierCreateVO);

    void updateCourier(CourierUpdateVO courierUpdateVO);

    void delete(@NotNull(message = "id不能为空") Long id);
}
