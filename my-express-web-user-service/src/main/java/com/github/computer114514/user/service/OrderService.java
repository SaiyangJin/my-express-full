package com.github.computer114514.user.service;

import com.github.computer114514.user.vo.GetPriceVO;
import com.github.computer114514.user.vo.MailingSaveVO;
import com.github.computer114514.user.vo.PriceVO;
import jakarta.validation.Valid;

public interface OrderService  {

    void mailingSave(MailingSaveVO mailingSaveVO);

    PriceVO getPrice(@Valid GetPriceVO getPriceVO);
}
