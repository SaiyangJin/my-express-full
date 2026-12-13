package com.github.computer114514.user.vo;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class GetPriceVO {
    @NotBlank(message = "请填写发件地址!")
    String startAddress;
    @NotBlank(message = "请填写收件地址!")
    String endAddress;
    @NotNull(message = "物品重量不能为空")
    Integer weight;
    @NotNull(message = "物品体积不能为空")
    Integer volume;
}
