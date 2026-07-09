package com.github.computer114514.web.manager.service.line;

import com.github.computer114514.common.dto.BasePageRequestDTO;
import com.github.computer114514.common.vo.BasePageVO;
import com.github.computer114514.web.manager.vo.courier.CourierCreateVO;
import com.github.computer114514.web.manager.vo.courier.CourierUpdateVO;
import com.github.computer114514.web.manager.vo.courier.CourierVO;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

public interface LineService {
    BasePageVO<CourierVO> getLinePageList(@Valid BasePageRequestDTO basePageRequestDTO);

    void create(@Valid CourierCreateVO courierCreateVO);

    void updateCourier(@Valid CourierUpdateVO courierUpdateVO);

    void delete(@NotNull(message = "id不能为空") Long id);
}
