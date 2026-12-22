package com.github.computer114514.oms.domain.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;


//因为只是数据的载体，可以做成Record
public record OrderPickedUpUpdateMsg(String orderId, @NotNull(message = "重量不能为空") @Min(value = 1, message = "重量必须大于0") Integer weight, @NotNull(message = "体积不能为空") @Min(value = 1, message = "体积必须大于0") Integer volume) {
}

