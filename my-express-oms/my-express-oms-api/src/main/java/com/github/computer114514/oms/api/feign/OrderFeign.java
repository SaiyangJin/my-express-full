package com.github.computer114514.oms.api.feign;

import com.github.computer114514.oms.domain.dto.MailingSaveDTO;
import com.github.computer114514.oms.domain.dto.OrderDTO;
import jakarta.validation.constraints.NotNull;

public interface OrderFeign {
    void save(MailingSaveDTO mailingSaveDTO);


    OrderDTO getByOrderId(String orderId);

    void onPickUp(String orderId, @NotNull(message = "请输入物品总量") Integer weight, @NotNull(message = "请输入物品体积") Integer volume);

}
