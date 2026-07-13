package com.github.computer114514.courier.service;

import com.github.computer114514.courier.vo.CourierBaseLoginVO;
import com.github.computer114514.courier.vo.CourierLoginRequestVO;

public interface CourierService  {
    CourierBaseLoginVO login(CourierLoginRequestVO courierLoginRequestVO);
}
