package com.github.computer114514.dto.manager.courier;

import lombok.Data;
import lombok.NonNull;

import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

@Data

public class CourierCreateDTO {
    @NonNull
    private Long organBid;
    @NonNull
    @Size(min=3,max = 20,message ="名称长度不合法!")
    private String name;
    @NonNull
    private String phone;
    @NonNull
    private String password;
    private String appImage;
}
