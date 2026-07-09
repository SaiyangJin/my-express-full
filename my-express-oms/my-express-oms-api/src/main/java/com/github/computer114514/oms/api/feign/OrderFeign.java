package com.github.computer114514.oms.api.feign;

import com.github.computer114514.oms.domain.dto.MailingSaveDTO;

public interface OrderFeign {
    void save(MailingSaveDTO mailingSaveDTO);

    void onPickUp(String orderId);

}
